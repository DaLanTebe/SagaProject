package com.demo.sagaproject.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    private String eventId = UUID.randomUUID().toString();
    private String type;
    private String orderId;
    private String sagaId;
    private Object data;
    private LocalDateTime timestamp = LocalDateTime.now();

    public static OrderEvent orderCreated(String orderId, String sagaId) {
        return new OrderEvent(UUID.randomUUID().toString(),
                "ORDER_CREATED",
                orderId,
                sagaId,
                null,
                LocalDateTime.now());
    }

    public static OrderEvent paymentCompleted(String orderId, String sagaId, String paymentId) {
        return new OrderEvent(UUID.randomUUID().toString(),
                "PAYMENT_COMPLETED",
                orderId,
                sagaId,
                paymentId,
                LocalDateTime.now());
    }

    public static OrderEvent paymentFailed(String orderId, String sagaId, String reason) {
        return new OrderEvent(UUID.randomUUID().toString(),
                "PAYMENT_FAILED",
                orderId,
                sagaId,
                reason,
                LocalDateTime.now());
    }

    public static OrderEvent inventoryReserved(String orderId, String sagaId) {
        return new OrderEvent(UUID.randomUUID().toString(),
                "INVENTORY_RESERVED",
                orderId,
                sagaId,
                null,
                LocalDateTime.now());
    }

    public static OrderEvent inventoryRejected(String orderId, String sagaId, String reason) {
        return new OrderEvent(UUID.randomUUID().toString(),
                "INVENTORY_REJECTED",
                orderId,
                sagaId,
                reason,
                LocalDateTime.now());
    }

    public static OrderEvent orderCompleted(String orderId, String sagaId) {
        return new OrderEvent(UUID.randomUUID().toString(),
                "ORDER_COMPLETED",
                orderId,
                sagaId,
                null,
                LocalDateTime.now());
    }

    public static OrderEvent orderCancelled(String orderId, String sagaId, String reason) {
        return new OrderEvent(UUID.randomUUID().toString(),
                "ORDER_CANCELLED",
                orderId,
                sagaId,
                reason,
                LocalDateTime.now());
    }
}
