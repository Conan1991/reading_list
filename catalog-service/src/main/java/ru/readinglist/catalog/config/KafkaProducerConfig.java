package ru.readinglist.catalog.config;

import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import ru.readinglist.shared.event.BookCreatedEvent;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class KafkaProducerConfig {

    @Bean
    public ProducerFactory<String, BookCreatedEvent> producerFactory(
            KafkaProperties kafkaProperties,
            JsonMapper jsonMapper) {
        var props = kafkaProperties.buildProducerProperties();
        // Use Spring-managed JsonMapper to properly handle LocalDateTime via JavaTimeModule
        var serializer = new JacksonJsonSerializer<BookCreatedEvent>(jsonMapper);
        return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), serializer);
    }

    @Bean
    public KafkaTemplate<String, BookCreatedEvent> kafkaTemplate(
            ProducerFactory<String, BookCreatedEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}