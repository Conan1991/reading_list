package ru.readinglist.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.readinglist.shared.dto.ErrorResponse;

import java.util.UUID;

@RestController
@RequestMapping("/api/users/{userId}/profile")
public class UserProfileController {

    @GetMapping
    public ResponseEntity<ErrorResponse> getProfile(@PathVariable UUID userId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet",
                        "/api/users/%s/profile".formatted(userId)));
    }

    @PutMapping
    public ResponseEntity<ErrorResponse> updateProfile(@PathVariable UUID userId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(new ErrorResponse(501, "Not Implemented", "Not implemented yet",
                        "/api/users/%s/profile".formatted(userId)));
    }
}
