package ru.readinglist.user.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import ru.readinglist.shared.event.BookCreatedEvent;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConsumerFactory<String, BookCreatedEvent> consumerFactory(
            KafkaProperties kafkaProperties,
            ObjectMapper objectMapper) {
        var props = kafkaProperties.buildConsumerProperties(null);
        // useTypeHeaders=false: deserialize directly to BookCreatedEvent without type headers
        var deserializer = new JsonDeserializer<>(BookCreatedEvent.class, objectMapper, false);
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
