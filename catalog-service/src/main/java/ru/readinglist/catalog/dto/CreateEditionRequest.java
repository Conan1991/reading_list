package ru.readinglist.catalog.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateEditionRequest(
        Integer publicationYear,
        @NotBlank String language,
        String isbn,
        String coverUrl,
        Integer pageCount,
        String publisher,
        String format
) {
}
