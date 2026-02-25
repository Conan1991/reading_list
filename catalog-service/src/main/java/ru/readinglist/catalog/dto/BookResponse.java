package ru.readinglist.catalog.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookResponse(
        UUID id,
        String title,
        String author,
        String description,
        String approvalStatus,
        UUID createdByUserId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
