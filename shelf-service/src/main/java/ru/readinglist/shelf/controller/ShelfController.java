package ru.readinglist.shelf.controller;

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

@RestController
@RequestMapping("/api/shelves")
@RequiredArgsConstructor
public class ShelfController {

    private final ShelfService shelfService;

    @PostMapping
    public ResponseEntity<ShelfResponse> createShelf(@Valid @RequestBody CreateShelfRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shelfService.createShelf(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShelfResponse> getShelfById(@PathVariable UUID id) {
        return ResponseEntity.ok(shelfService.getShelfById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ShelfResponse>> getShelfsByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(shelfService.getShelfsByUserId(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ErrorResponse> updateShelf(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet", "/api/shelves/" + id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ErrorResponse> deleteShelf(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet", "/api/shelves/" + id));
    }
}
