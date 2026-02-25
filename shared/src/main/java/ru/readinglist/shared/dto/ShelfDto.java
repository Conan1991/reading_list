package ru.readinglist.shared.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for inter-service communication — represents a shelf from shelf-service.
 */
public record ShelfDto(
        UUID id,
        UUID userId,
        UUID parentId,
        String name,
        String description,
        boolean isPublic,
        int sortOrder,
        LocalDateTime createdAt
) {
}
