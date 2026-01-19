package com.demo.sagaproject.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

@Configuration
@Slf4j
public class TestProducer {

    @Bean
    public CommandLineRunner sendTestMessages(KafkaTemplate<String, Object> kafkaTemplate) {
        return args -> {
            new Thread(() -> {
                try {
                    Thread.sleep(5000);

                    Scanner scanner = new Scanner(System.in);
                    System.out.println("\n=== ТЕСТИРОВАНИЕ SAGA PATTERN ===");
                    System.out.println("1. Отправить тестовое сообщение оплаты");
                    System.out.println("2. Отправить тестовое сообщение инвентаря");
                    System.out.println("Введите номер (или любой другой символ для выхода): ");

                    if (scanner.hasNextInt()) {
                        int choice = scanner.nextInt();

                        Map<String, Object> testMessage = new HashMap<>();
                        testMessage.put("test", "Это тестовое сообщение");
                        testMessage.put("timestamp", System.currentTimeMillis());

                        switch (choice) {
                            case 1:
                                kafkaTemplate.send("payment-results", "test-key", testMessage);
                                log.info("Отправлено тестовое сообщение в payment-results");
                                break;
                            case 2:
                                kafkaTemplate.send("inventory-results", "test-key", testMessage);
                                log.info("Отправлено тестовое сообщение в inventory-results");
                                break;
                        }
                    }

                    scanner.close();

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        };
    }
}
