package ru.readinglist.user.config;

import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import ru.readinglist.shared.event.BookCreatedEvent;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConsumerFactory<String, BookCreatedEvent> consumerFactory(
            KafkaProperties kafkaProperties,
            JsonMapper jsonMapper) {
        var props = kafkaProperties.buildConsumerProperties();
        // useTypeHeaders=false: deserialize directly to BookCreatedEvent without type headers
        var deserializer = new JacksonJsonDeserializer<>(BookCreatedEvent.class, jsonMapper, false);
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, BookCreatedEvent> kafkaListenerContainerFactory(
            ConsumerFactory<String, BookCreatedEvent> consumerFactory) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, BookCreatedEvent>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
}