package ru.readinglist.catalog.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateBookRequest(
        @NotBlank String title,
        @NotBlank String author,
        String description,
        UUID createdByUserId
) {
}
