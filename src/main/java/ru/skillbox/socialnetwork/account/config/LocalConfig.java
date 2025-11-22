package ru.skillbox.socialnetwork.account.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import ru.skillbox.socialnetwork.account.service.EventPublisher;

@Configuration
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "false")
public class LocalConfig {

    @Bean
    @Primary
    public EventPublisher eventPublisher() {
        // Заглушка для EventPublisher когда Kafka отключена
        return new EventPublisher(null) {
            // Просто наследуем все методы от родителя
            // В родительском классе уже есть реализация с проверкой на null
        };
    }
}