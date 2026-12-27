package com.acme.shop;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgres() {
        return new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"));
    }

    // Spring Boot 3.3 has no service connection for this KafkaContainer, so the address is registered by hand.
    @Bean
    KafkaContainer kafka(DynamicPropertyRegistry properties) {
        KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("apache/kafka:3.8.1"));
        properties.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        return kafka;
    }
}
