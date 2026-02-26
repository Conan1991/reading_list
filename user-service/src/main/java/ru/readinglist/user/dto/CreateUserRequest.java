package ru.readinglist.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to register a new user account")
public record CreateUserRequest(
        @Schema(description = "Unique username", example = "johndoe", minLength = 3, maxLength = 50)
        @NotBlank @Size(min = 3, max = 50) String username,

        @Schema(description = "Email address", example = "john@example.com")
        @NotBlank @Email String email,

        @Schema(description = "Password (stored as-is, min 4 chars)", example = "secret123", minLength = 4)
        @NotBlank @Size(min = 4, max = 255) String password
) {
}
