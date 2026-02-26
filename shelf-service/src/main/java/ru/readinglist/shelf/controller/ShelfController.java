package ru.readinglist.shelf.controller;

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
import ru.readinglist.shelf.dto.CreateShelfRequest;
import ru.readinglist.shelf.dto.ShelfResponse;
import ru.readinglist.shelf.service.ShelfService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Shelves", description = "Personal bookshelf management with hierarchical structure")
@RestController
@RequestMapping("/api/shelves")
@RequiredArgsConstructor
public class ShelfController {

    private final ShelfService shelfService;

    @Operation(summary = "Create a shelf",
            description = "Creates a new shelf for a user. Validates user existence via REST call to user-service. Supports parent-child hierarchy.")
    @ApiResponse(responseCode = "201", description = "Shelf created successfully")
    @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "User or parent shelf not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "user-service unavailable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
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
