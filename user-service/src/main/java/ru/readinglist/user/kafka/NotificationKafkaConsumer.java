package ru.readinglist.user.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.readinglist.shared.event.BookCreatedEvent;
import ru.readinglist.user.entity.Notification;
import ru.readinglist.user.entity.NotificationType;
import ru.readinglist.user.repository.NotificationRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationKafkaConsumer {

    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = "${app.kafka.topics.book-created}", groupId = "${spring.kafka.consumer.group-id}")
    public void handleBookCreated(BookCreatedEvent event) {
        log.info("Received BookCreatedEvent: bookId={}, createdByUserId={}", event.bookId(), event.createdByUserId());

        if (event.createdByUserId() == null) {
            log.debug("BookCreatedEvent has no createdByUserId, skipping notification");
            return;
        }

        var notification = Notification.builder()
                .userId(event.createdByUserId())
                .type(NotificationType.BOOK_CREATED)
                .message("Book '" + event.title() + "' by " + event.author() + " has been added to the catalog")
                .isRead(false)
                .build();

        notificationRepository.save(notification);
        log.info("Saved BOOK_CREATED notification for userId={}", event.createdByUserId());
    }
}
