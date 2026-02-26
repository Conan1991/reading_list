package ru.readinglist.catalog.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.readinglist.catalog.dto.CreateEditionRequest;
import ru.readinglist.catalog.dto.EditionResponse;
import ru.readinglist.shared.dto.ErrorResponse;

import java.util.List;
import java.util.UUID;

@Tag(name = "Editions", description = "Book edition management")
@RestController
public class EditionController {

    @Operation(summary = "Add an edition to a book (not implemented)")
    @ApiResponse(responseCode = "501", description = "Not implemented",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/api/books/{bookId}/editions")
    public ResponseEntity<ErrorResponse> createEdition(
            @Parameter(description = "Book UUID") @PathVariable UUID bookId,
            @Valid @RequestBody CreateEditionRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet",
                        "/api/books/%s/editions".formatted(bookId)));
    }

    @Operation(summary = "Get all editions of a book")
    @ApiResponse(responseCode = "200", description = "List of editions")
    @GetMapping("/api/books/{bookId}/editions")
    public ResponseEntity<List<EditionResponse>> getEditions(
            @Parameter(description = "Book UUID") @PathVariable UUID bookId) {
        return ResponseEntity.ok(List.of());
    }

    @Operation(summary = "Get edition by ID (not implemented)")
    @ApiResponse(responseCode = "501", description = "Not implemented",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/api/editions/{id}")
    public ResponseEntity<ErrorResponse> getEditionById(
            @Parameter(description = "Edition UUID") @PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet", "/api/editions/" + id));
    }
}
