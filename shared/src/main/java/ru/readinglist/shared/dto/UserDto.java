package ru.readinglist.shared.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for inter-service communication — represents a user from user-service.
 */
public record UserDto(
        UUID id,
        String username,
        String email,
        boolean isActive,
        boolean isAdmin,
        LocalDateTime createdAt
) {
}
