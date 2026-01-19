package com.demo.sagaproject.kafka;


import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String topic, String key, Object message) {
        kafkaTemplate.send(topic, key, message)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Отправлено сообщение в топик {}: {}", topic, message);
                    } else {
                        log.error("Ошибка отправки в топик {}: {}", topic, ex.getMessage());
                    }
                });
    }

    public void sendOrderEvent(OrderEvent event) {
        sendMessage("order-events", event.getOrderId(), event);
    }
}
