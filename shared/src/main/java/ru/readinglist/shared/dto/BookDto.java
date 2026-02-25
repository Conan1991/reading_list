package ru.readinglist.shared.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for inter-service communication — represents a book from catalog-service.
 */
public record BookDto(
        UUID id,
        String title,
        String author,
        String description,
        String approvalStatus,
        LocalDateTime createdAt
) {
}
