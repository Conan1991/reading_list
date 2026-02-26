package ru.readinglist.shelf.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Bookshelf data")
public record ShelfResponse(
        @Schema(description = "Shelf UUID")
        UUID id,

        @Schema(description = "Owner user UUID", example = "a0000000-0000-0000-0000-000000000001")
        UUID userId,

        @Schema(description = "Parent shelf UUID (null if root shelf)")
        UUID parentId,

        @Schema(description = "Shelf name", example = "Favourites")
        String name,

        @Schema(description = "Optional description", example = "My favourite books")
        String description,

        @Schema(description = "Cover image URL")
        String coverUrl,

        @Schema(description = "Visible to other users", example = "true")
        boolean isPublic,

        @Schema(description = "Sort order among sibling shelves", example = "0")
        int sortOrder,

        @Schema(description = "Creation timestamp", example = "2026-01-01T10:00:00")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp", example = "2026-01-02T12:00:00")
        LocalDateTime updatedAt
) {
}
