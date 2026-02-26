package ru.readinglist.catalog.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.readinglist.shared.event.BookCreatedEvent;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookEventProducer {

    private final KafkaTemplate<String, BookCreatedEvent> kafkaTemplate;

    @Value("${app.kafka.topics.book-created}")
    private String bookCreatedTopic;

    public void publishBookCreated(BookCreatedEvent event) {
        kafkaTemplate
                .send(bookCreatedTopic, event.bookId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish BookCreatedEvent for bookId={}", event.bookId(), ex);
                    } else {
                        log.info("Published BookCreatedEvent: bookId={}, partition={}, offset={}",
                                event.bookId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
