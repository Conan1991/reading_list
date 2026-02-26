package ru.readinglist.shared.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookCreatedEvent(
        UUID bookId,
        String title,
        String author,
        UUID createdByUserId,
        LocalDateTime createdAt) {
}
