package ru.readinglist.shelf.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.readinglist.shared.dto.ErrorResponse;
import ru.readinglist.shared.dto.ShelfExportResponse;
import ru.readinglist.shelf.dto.CreateShelfRequest;
import ru.readinglist.shelf.dto.ShelfResponse;
import ru.readinglist.shelf.service.ShelfFileService;
import ru.readinglist.shelf.service.ShelfService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Shelves", description = "Personal bookshelf management with hierarchical structure")
@RestController
@RequestMapping("/api/shelves")
@RequiredArgsConstructor
public class ShelfController {

    private final ShelfService shelfService;
    private final ShelfFileService shelfFileService;

    @Operation(summary = "Create a shelf",
            description = "Creates a new shelf for a user. Validates user existence via REST call to user-service. "
                    + "Supports parent-child hierarchy. Protected by RateLimiter (100 req/min) and CircuitBreaker (opens at 50% failures).")
    @ApiResponse(responseCode = "201", description = "Shelf created successfully")
    @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "User or parent shelf not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "429", description = "Rate limit exceeded (100 requests/minute)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "user-service unavailable or circuit breaker is open",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @RateLimiter(name = "createShelf")
    @CircuitBreaker(name = "createShelf")
    @PostMapping
    public ResponseEntity<ShelfResponse> createShelf(@Valid @RequestBody CreateShelfRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shelfService.createShelf(request));
    }

    @Operation(summary = "Get shelf by ID")
    @ApiResponse(responseCode = "200", description = "Shelf found")
    @ApiResponse(responseCode = "404", description = "Shelf not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ResponseEntity<ShelfResponse> getShelfById(
            @Parameter(description = "Shelf UUID") @PathVariable UUID id) {
        return ResponseEntity.ok(shelfService.getShelfById(id));
    }

    @Operation(summary = "Get all shelves for a user")
    @ApiResponse(responseCode = "200", description = "List of shelves")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ShelfResponse>> getShelfsByUser(
            @Parameter(description = "User UUID") @PathVariable UUID userId) {
        return ResponseEntity.ok(shelfService.getShelfsByUserId(userId));
    }

    @Operation(summary = "List books on a shelf")
    @ApiResponse(responseCode = "200", description = "List of book UUIDs")
    @ApiResponse(responseCode = "404", description = "Shelf not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{shelfId}/books")
    public ResponseEntity<List<UUID>> getBooksOnShelf(
            @Parameter(description = "Shelf UUID") @PathVariable UUID shelfId) {
        return ResponseEntity.ok(shelfService.getBooksOnShelf(shelfId));
    }

    @Operation(summary = "Add a book to a shelf",
            description = "Associates a catalog-service book UUID with this shelf.")
    @ApiResponse(responseCode = "204", description = "Book added")
    @ApiResponse(responseCode = "400", description = "Book already on shelf",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Shelf not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/{shelfId}/books/{bookId}")
    public ResponseEntity<Void> addBookToShelf(
            @Parameter(description = "Shelf UUID") @PathVariable UUID shelfId,
            @Parameter(description = "Book UUID from catalog-service") @PathVariable UUID bookId) {
        shelfService.addBookToShelf(shelfId, bookId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove a book from a shelf")
    @ApiResponse(responseCode = "204", description = "Book removed")
    @ApiResponse(responseCode = "404", description = "Shelf not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{shelfId}/books/{bookId}")
    public ResponseEntity<Void> removeBookFromShelf(
            @Parameter(description = "Shelf UUID") @PathVariable UUID shelfId,
            @Parameter(description = "Book UUID") @PathVariable UUID bookId) {
        shelfService.removeBookFromShelf(shelfId, bookId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Export all user shelves to JSONL file",
            description = "Exports shelves with their book IDs into local storage using java.nio APIs. "
                    + "If fileName is not provided, a timestamped file name is generated.")
    @ApiResponse(responseCode = "200", description = "Export completed")
    @ApiResponse(responseCode = "500", description = "Export failed",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/user/{userId}/export")
    public ResponseEntity<ShelfExportResponse> exportShelves(
            @Parameter(description = "User UUID") @PathVariable UUID userId,
            @Parameter(description = "Optional output file name, e.g. shelves-export.jsonl")
            @RequestParam(required = false) String fileName) {
        return ResponseEntity.ok(shelfFileService.exportShelvesToFile(userId, fileName));
    }

    @Operation(summary = "Update shelf (not implemented)")
    @ApiResponse(responseCode = "501", description = "Not implemented",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ResponseEntity<ErrorResponse> updateShelf(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet", "/api/shelves/" + id));
    }

    @Operation(summary = "Delete shelf (not implemented)")
    @ApiResponse(responseCode = "501", description = "Not implemented",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<ErrorResponse> deleteShelf(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet", "/api/shelves/" + id));
    }
}
