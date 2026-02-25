package ru.readinglist.shared.dto;

import java.util.UUID;

/**
 * DTO for inter-service communication — represents a book edition from catalog-service.
 */
public record EditionDto(
        UUID id,
        UUID bookId,
        Integer publicationYear,
        String language,
        String isbn,
        String coverUrl,
        Integer pageCount,
        String publisher,
        String format
) {
}
