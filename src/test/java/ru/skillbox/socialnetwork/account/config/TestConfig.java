package ru.skillbox.socialnetwork.account.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(basePackages = "ru.skillbox.socialnetwork.account.repository")
@EnableTransactionManagement
public class TestConfig {
}
