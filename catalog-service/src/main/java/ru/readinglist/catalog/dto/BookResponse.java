package ru.readinglist.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Book catalog entry")
public record BookResponse(
        @Schema(description = "Book UUID", example = "00000000-0000-0000-0000-000000000001")
        UUID id,

        @Schema(description = "Book title", example = "Clean Code")
        String title,

        @Schema(description = "Author full name", example = "Robert C. Martin")
        String author,

        @Schema(description = "Short description")
        String description,

        @Schema(description = "Approval status", example = "APPROVED",
                allowableValues = {"PENDING", "APPROVED", "REJECTED"})
        String approvalStatus,

        @Schema(description = "UUID of the user who added the book",
                example = "a0000000-0000-0000-0000-000000000001")
        UUID createdByUserId,

        @Schema(description = "Creation timestamp", example = "2026-01-01T10:00:00")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp", example = "2026-01-02T12:00:00")
        LocalDateTime updatedAt
) {
}
