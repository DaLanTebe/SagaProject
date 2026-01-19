package com.demo.sagaproject.kafka;

import com.demo.sagaproject.saga.SimpleSaga;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class KafkaConsumerService {

    private final SimpleSaga simpleSaga;
    private final ObjectMapper objectMapper;

    public KafkaConsumerService(SimpleSaga simpleSaga, ObjectMapper objectMapper) {
        this.simpleSaga = simpleSaga;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "payment-results", groupId = "saga-group")
    public void listenPaymentResults(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, Map.class);
            String sagaId = (String) data.get("sagaId");
            String status = (String) data.get("status");
            String step = (String) data.get("step");

            log.info("Получен результат оплаты для саги {}: {}", sagaId, status);

            if ("SUCCESS".equals(status)) {
                simpleSaga.handleStepSuccess(sagaId, step, data);
            } else {
                String error = (String) data.get("error");
                simpleSaga.handleStepFailure(sagaId, step, error);
            }

        } catch (Exception e) {
            log.error("Ошибка обработки платежа: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "inventory-results", groupId = "saga-group")
    public void listenInventoryResults(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, Map.class);
            String sagaId = (String) data.get("sagaId");
            String status = (String) data.get("status");
            String step = (String) data.get("step");

            log.info("Получен результат резервирования для саги {}: {}", sagaId, status);

            if ("SUCCESS".equals(status)) {
                simpleSaga.handleStepSuccess(sagaId, step, data);
            } else {
                String error = (String) data.get("error");
                simpleSaga.handleStepFailure(sagaId, step, error);
            }

        } catch (Exception e) {
            log.error("Ошибка обработки инвентаря: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "order-results", groupId = "saga-group")
    public void listenOrderResults(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, Map.class);
            String sagaId = (String) data.get("sagaId");
            String status = (String) data.get("status");
            String step = (String) data.get("step");

            log.info("Получен результат заказа для саги {}: {}", sagaId, status);

            if ("SUCCESS".equals(status)) {
                simpleSaga.handleStepSuccess(sagaId, step, data);
            } else {
                String error = (String) data.get("error");
                simpleSaga.handleStepFailure(sagaId, step, error);
            }

        } catch (Exception e) {
            log.error("Ошибка обработки заказа: {}", e.getMessage());
        }
    }
}
