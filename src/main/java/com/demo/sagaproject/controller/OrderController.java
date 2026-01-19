package com.demo.sagaproject.controller;

import com.demo.sagaproject.order.Order;
import com.demo.sagaproject.order.OrderRepository;
import com.demo.sagaproject.saga.SimpleSaga;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@Slf4j
public class OrderController {

    private final SimpleSaga simpleSaga;
    private final OrderRepository orderRepository;

    public OrderController(SimpleSaga simpleSaga, OrderRepository orderRepository) {
        this.simpleSaga = simpleSaga;
        this.orderRepository = orderRepository;
    }

    // Создать новый заказ
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestBody Map<String, Object> request) {

        try {
            // Создаем заказ
            Order order = new Order();
            order.setCustomerId((String) request.get("customerId"));
            order.setProductId((String) request.get("productId"));
            order.setQuantity(Integer.parseInt(request.get("quantity").toString()));
            order.setTotalPrice(Double.parseDouble(request.get("totalPrice").toString()));

            // Начинаем сагу
            String sagaId = simpleSaga.startSaga(order);

            return ResponseEntity.ok(Map.of(
                    "message", "Заказ создан, сага начата",
                    "orderId", order.getId(),
                    "sagaId", sagaId,
                    "status", "PROCESSING"
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }

    // Получить статус заказа
    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable UUID orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            Map<String, Object> sagaStatus = simpleSaga.getSagaStatus(order.getSagaId());

            return ResponseEntity.ok(Map.of(
                    "order", order,
                    "saga", sagaStatus
            ));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Получить статус саги
    @GetMapping("/saga/{sagaId}")
    public ResponseEntity<Map<String, Object>> getSagaStatus(@PathVariable String sagaId) {
        Map<String, Object> status = simpleSaga.getSagaStatus(sagaId);

        if (status.containsKey("orderStatus")) {
            return ResponseEntity.ok(status);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Симулировать успешную оплату (для тестов)
    @PostMapping("/simulate/payment-success/{sagaId}")
    public ResponseEntity<String> simulatePaymentSuccess(@PathVariable String sagaId) {
        // В реальном приложении это делает Payment Service
        simpleSaga.handleStepSuccess(sagaId, "PROCESS_PAYMENT", "Payment successful");
        return ResponseEntity.ok("Payment simulation sent");
    }

    // Симулировать неудачную оплату (для тестов)
    @PostMapping("/simulate/payment-failure/{sagaId}")
    public ResponseEntity<String> simulatePaymentFailure(@PathVariable String sagaId) {
        simpleSaga.handleStepFailure(sagaId, "PROCESS_PAYMENT", "Insufficient funds");
        return ResponseEntity.ok("Payment failure simulation sent");
    }

    // Симулировать успешное резервирование (для тестов)
    @PostMapping("/simulate/inventory-success/{sagaId}")
    public ResponseEntity<String> simulateInventorySuccess(@PathVariable String sagaId) {
        simpleSaga.handleStepSuccess(sagaId, "RESERVE_INVENTORY", "Inventory reserved");
        return ResponseEntity.ok("Inventory simulation sent");
    }

    // Симулировать неудачное резервирование (для тестов)
    @PostMapping("/simulate/inventory-failure/{sagaId}")
    public ResponseEntity<String> simulateInventoryFailure(@PathVariable String sagaId) {
        simpleSaga.handleStepFailure(sagaId, "RESERVE_INVENTORY", "Out of stock");
        return ResponseEntity.ok("Inventory failure simulation sent");
    }
}
