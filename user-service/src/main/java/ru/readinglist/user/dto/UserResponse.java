package ru.readinglist.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "User account data")
public record UserResponse(
        @Schema(description = "User UUID", example = "a0000000-0000-0000-0000-000000000001")
        UUID id,

        @Schema(description = "Username", example = "johndoe")
        String username,

        @Schema(description = "Email address", example = "john@example.com")
        String email,

        @Schema(description = "Whether the account is active", example = "true")
        boolean isActive,

        @Schema(description = "Whether the user has admin privileges", example = "false")
        boolean isAdmin,

        @Schema(description = "Account creation timestamp", example = "2026-01-01T10:00:00")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp", example = "2026-01-02T12:00:00")
        LocalDateTime updatedAt
) {
}
