package ru.readinglist.shelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateShelfRequest(
        @NotNull UUID userId,
        @NotBlank String name,
        String description,
        UUID parentId,
        String coverUrl,
        Boolean isPublic
) {
}
