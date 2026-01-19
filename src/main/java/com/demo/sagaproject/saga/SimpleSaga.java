package com.demo.sagaproject.saga;

import com.demo.sagaproject.kafka.KafkaProducerService;
import com.demo.sagaproject.order.Order;
import com.demo.sagaproject.order.OrderRepository;
import com.demo.sagaproject.order.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class SimpleSaga {

    // Шаги нашей саги (порядок важен!)
    private final Map<String, SagaStep> steps = new LinkedHashMap<>();

    // Текущие выполняющиеся саги
    private final Map<String, String> activeSagas = new HashMap<>();

    // История шагов для каждой саги
    private final Map<String, List<String>> sagaHistory = new HashMap<>();

    private final KafkaProducerService kafkaProducer;
    private final OrderRepository orderRepository;

    public SimpleSaga(KafkaProducerService kafkaProducer, OrderRepository orderRepository) {
        this.kafkaProducer = kafkaProducer;
        this.orderRepository = orderRepository;

        // Определяем шаги саги
        initSteps();
    }

    private void initSteps() {
        // Шаг 1: Создать заказ
        steps.put("CREATE_ORDER", new SagaStep("CREATE_ORDER", "order-commands", "PROCESS_PAYMENT"));

        // Шаг 2: Обработать оплату
        steps.put("PROCESS_PAYMENT", new SagaStep("PROCESS_PAYMENT", "payment-commands", "RESERVE_INVENTORY"));
        // Если оплата не прошла, откатываемся к отмене заказа
        steps.get("PROCESS_PAYMENT").setCompensationStep("CANCEL_ORDER");

        // Шаг 3: Зарезервировать товар
        steps.put("RESERVE_INVENTORY", new SagaStep("RESERVE_INVENTORY", "inventory-commands", "COMPLETE_ORDER"));
        // Если товара нет, откатываем оплату
        steps.get("RESERVE_INVENTORY").setCompensationStep("REFUND_PAYMENT");

        // Шаг 4: Завершить заказ
        steps.put("COMPLETE_ORDER", new SagaStep("COMPLETE_ORDER", "order-commands", null));

        // Компенсирующие шаги
        steps.put("CANCEL_ORDER", new SagaStep("CANCEL_ORDER", "order-commands", null));
        steps.put("REFUND_PAYMENT", new SagaStep("REFUND_PAYMENT", "payment-commands", "CANCEL_ORDER"));
    }

    public String startSaga(Order order) {
        String sagaId = UUID.randomUUID().toString();
        order.setSagaId(sagaId);
        order.setStatus(OrderStatus.CREATED);
        orderRepository.save(order);

        activeSagas.put(sagaId, "CREATE_ORDER");
        sagaHistory.put(sagaId, new ArrayList<>());

        log.info("Начата новая сага: {} для заказа: {}", sagaId, order.getId());

        executeStep(sagaId, "CREATE_ORDER", order);

        return sagaId;
    }

    private void executeStep(String sagaId, String stepName, Order order) {
        SagaStep step = steps.get(stepName);
        if (step == null) {
            log.error("Шаг не найден: {}", stepName);
            return;
        }

        sagaHistory.get(sagaId).add(stepName);
        activeSagas.put(sagaId, stepName);

        log.info("Выполняем шаг: {} для саги: {}", stepName, sagaId);

        Map<String, Object> message = new HashMap<>();
        message.put("sagaId", sagaId);
        message.put("orderId", order.getId().toString());
        message.put("step", stepName);
        message.put("orderData", order);

        kafkaProducer.sendMessage(step.getTopic(), sagaId, message);
    }

    public void handleStepSuccess(String sagaId, String stepName, Object result) {
        log.info("Шаг {} успешно выполнен для саги: {}", stepName, sagaId);

        orderRepository.findBySagaId(sagaId).ifPresent(order -> {
            updateOrderStatus(order, stepName, true);

            SagaStep currentStep = steps.get(stepName);

            if (currentStep != null && currentStep.getNextStep() != null) {
                executeStep(sagaId, currentStep.getNextStep(), order);
            } else {
                completeSaga(sagaId);
            }
        });
    }

    public void handleStepFailure(String sagaId, String stepName, String error) {
        log.error("Шаг {} провалился для саги: {}. Ошибка: {}", stepName, sagaId, error);

        orderRepository.findBySagaId(sagaId).ifPresent(order -> {
            updateOrderStatus(order, stepName, false);
            order.setErrorMessage(error);
            orderRepository.save(order);

            startCompensation(sagaId, stepName, order);
        });
    }

    private void startCompensation(String sagaId, String failedStep, Order order) {
        SagaStep step = steps.get(failedStep);
        if (step != null && step.getCompensationStep() != null) {
            log.info("Запускаем компенсацию для шага {}. Компенсирующий шаг: {}",
                    failedStep, step.getCompensationStep());

            executeStep(sagaId, step.getCompensationStep(), order);
        } else {
            log.error("Нет компенсирующего шага для: {}", failedStep);
            completeSaga(sagaId);
        }
    }

    private void completeSaga(String sagaId) {
        activeSagas.remove(sagaId);
        log.info("Сага {} завершена. История шагов: {}",
                sagaId, sagaHistory.get(sagaId));
    }

    private void updateOrderStatus(Order order, String stepName, boolean success) {
        switch (stepName) {
            case "CREATE_ORDER":
                order.setStatus(success ? OrderStatus.PENDING : OrderStatus.CANCELLED);
                break;
            case "PROCESS_PAYMENT":
                order.setStatus(success ? OrderStatus.PAYMENT_COMPLETED : OrderStatus.PAYMENT_FAILED);
                break;
            case "RESERVE_INVENTORY":
                order.setStatus(success ? OrderStatus.INVENTORY_RESERVED : OrderStatus.INVENTORY_REJECTED);
                break;
            case "COMPLETE_ORDER":
                order.setStatus(OrderStatus.COMPLETED);
                break;
            case "CANCEL_ORDER":
                order.setStatus(OrderStatus.CANCELLED);
                break;
        }
        orderRepository.save(order);
    }

    public Map<String, Object> getSagaStatus(String sagaId) {
        Map<String, Object> status = new HashMap<>();
        status.put("sagaId", sagaId);
        status.put("currentStep", activeSagas.get(sagaId));
        status.put("history", sagaHistory.get(sagaId));
        status.put("isActive", activeSagas.containsKey(sagaId));

        orderRepository.findBySagaId(sagaId).ifPresent(order -> {
            status.put("orderStatus", order.getStatus());
            status.put("error", order.getErrorMessage());
        });

        return status;
    }
}
