package ru.readinglist.shelf.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Request to create a bookshelf")
public record CreateShelfRequest(
        @Schema(description = "Owner user UUID", example = "a0000000-0000-0000-0000-000000000001",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID userId,

        @Schema(description = "Shelf name", example = "Favourites",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String name,

        @Schema(description = "Optional description", example = "My favourite books")
        String description,

        @Schema(description = "Parent shelf UUID for creating a sub-shelf (leave null for root shelf)")
        UUID parentId,

        @Schema(description = "Cover image URL")
        String coverUrl,

        @Schema(description = "Whether the shelf is visible to other users", example = "true")
        Boolean isPublic
) {
}
