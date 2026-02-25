package ru.readinglist.user.dto;

import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        UUID userId,
        String displayName,
        String avatarUrl,
        String bio
) {
}
