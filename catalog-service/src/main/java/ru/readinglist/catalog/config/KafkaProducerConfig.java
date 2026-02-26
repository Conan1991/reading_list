package ru.readinglist.catalog.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;
import ru.readinglist.shared.event.BookCreatedEvent;

@Configuration
public class KafkaProducerConfig {

    @Bean
    public ProducerFactory<String, BookCreatedEvent> producerFactory(
            KafkaProperties kafkaProperties,
            ObjectMapper objectMapper) {
        var props = kafkaProperties.buildProducerProperties(null);
        // Use Spring-managed ObjectMapper to properly handle LocalDateTime via JavaTimeModule
        var serializer = new JsonSerializer<BookCreatedEvent>(objectMapper);
        return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), serializer);
    }

    @Bean
    public KafkaTemplate<String, BookCreatedEvent> kafkaTemplate(
            ProducerFactory<String, BookCreatedEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
