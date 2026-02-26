package ru.readinglist.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to add an edition of a book")
public record CreateEditionRequest(
        @Schema(description = "Publication year", example = "2008")
        Integer publicationYear,

        @Schema(description = "Language code (ISO 639-1)", example = "en",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String language,

        @Schema(description = "ISBN-13", example = "978-0132350884")
        String isbn,

        @Schema(description = "Cover image URL")
        String coverUrl,

        @Schema(description = "Number of pages", example = "464")
        Integer pageCount,

        @Schema(description = "Publisher name", example = "Prentice Hall")
        String publisher,

        @Schema(description = "Format", example = "PAPERBACK",
                allowableValues = {"PAPERBACK", "HARDCOVER", "EBOOK", "AUDIOBOOK"})
        String format
) {
}
