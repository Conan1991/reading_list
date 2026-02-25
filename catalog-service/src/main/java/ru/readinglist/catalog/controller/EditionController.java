package ru.readinglist.catalog.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.readinglist.catalog.dto.CreateEditionRequest;
import ru.readinglist.catalog.dto.EditionResponse;
import ru.readinglist.shared.dto.ErrorResponse;

import java.util.List;
import java.util.UUID;

@RestController
public class EditionController {

    @PostMapping("/api/books/{bookId}/editions")
    public ResponseEntity<ErrorResponse> createEdition(@PathVariable UUID bookId,
                                                       @Valid @RequestBody CreateEditionRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet",
                        "/api/books/%s/editions".formatted(bookId)));
    }

    @GetMapping("/api/books/{bookId}/editions")
    public ResponseEntity<List<EditionResponse>> getEditions(@PathVariable UUID bookId) {
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/api/editions/{id}")
    public ResponseEntity<ErrorResponse> getEditionById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet", "/api/editions/" + id));
    }
}
