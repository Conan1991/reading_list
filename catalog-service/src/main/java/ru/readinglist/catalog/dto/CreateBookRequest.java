package ru.readinglist.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

@Schema(description = "Request to add a book to the catalog")
public record CreateBookRequest(
        @Schema(description = "Book title", example = "Clean Code")
        @NotBlank String title,

        @Schema(description = "Author full name", example = "Robert C. Martin")
        @NotBlank String author,

        @Schema(description = "Short description", example = "A Handbook of Agile Software Craftsmanship")
        String description,

        @Schema(description = "UUID of the user adding the book (used for BOOK_CREATED notification)",
                example = "a0000000-0000-0000-0000-000000000001")
        UUID createdByUserId
) {
}
