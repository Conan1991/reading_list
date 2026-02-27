package ru.readinglist.shared.dto;

public record ShelfExportResponse(
        String fileName,
        String filePath,
        int exportedCount
) {
}
