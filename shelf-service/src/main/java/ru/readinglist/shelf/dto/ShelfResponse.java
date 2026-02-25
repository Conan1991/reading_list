package ru.readinglist.shelf.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ShelfResponse(
        UUID id,
        UUID userId,
        UUID parentId,
        String name,
        String description,
        String coverUrl,
        boolean isPublic,
        int sortOrder,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
