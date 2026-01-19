package com.demo.sagaproject.order;

public enum OrderStatus {
    CREATED,           // Заказ создан
    PENDING,           // В обработке
    PAYMENT_PENDING,   // Ожидает оплаты
    PAYMENT_COMPLETED, // Оплачен
    PAYMENT_FAILED,    // Ошибка оплаты
    INVENTORY_RESERVED,// Товары зарезервированы
    INVENTORY_REJECTED,// Товаров нет в наличии
    COMPLETED,         // Заказ завершен
    CANCELLED          // Заказ отменен
}
