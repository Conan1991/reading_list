package ru.readinglist.catalog.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record EditionResponse(
        UUID id,
        UUID bookId,
        Integer publicationYear,
        String language,
        String isbn,
        String coverUrl,
        Integer pageCount,
        String publisher,
        String format,
        LocalDateTime createdAt
) {
}
