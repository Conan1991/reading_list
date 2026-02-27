package ru.readinglist.shelf.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.readinglist.shared.dto.ShelfExportResponse;
import ru.readinglist.shared.exception.InvalidRequestException;
import ru.readinglist.shared.exception.ServiceException;
import ru.readinglist.shelf.entity.Shelf;
import ru.readinglist.shelf.entity.ShelfBook;
import ru.readinglist.shelf.repository.ShelfBookRepository;
import ru.readinglist.shelf.repository.ShelfRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShelfFileService {

    private static final DateTimeFormatter FILE_TS =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT);

    private final ShelfRepository shelfRepository;
    private final ShelfBookRepository shelfBookRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.shelf-file.storage-dir:./data/shelf-io}")
    private String storageDir;

    public ShelfExportResponse exportShelvesToFile(UUID userId, String requestedFileName) {
        var shelves = shelfRepository.findByUserId(userId);
        var outputPath = resolveOutputPath(userId, requestedFileName);
        var booksByShelf = loadBooksByShelfId(shelves);

        var lines = shelves.stream()
                .map(shelf -> toRow(shelf, booksByShelf))
                .map(this::serialize)
                .toList();

        writeLines(outputPath, lines);

        log.info("Shelves export completed: userId={}, file={}, count={}", userId, outputPath, shelves.size());
        return new ShelfExportResponse(outputPath.getFileName().toString(), outputPath.toAbsolutePath().toString(), shelves.size());
    }

    private Map<UUID, List<UUID>> loadBooksByShelfId(List<Shelf> shelves) {
        var shelfIds = shelves.stream()
                .map(Shelf::getId)
                .toList();
        if (shelfIds.isEmpty()) {
            return Map.of();
        }
        return shelfBookRepository.findByShelfIdIn(shelfIds).stream()
                .collect(Collectors.groupingBy(
                        ShelfBook::getShelfId,
                        Collectors.mapping(ShelfBook::getBookId, Collectors.toList())));
    }

    private ShelfFileRow toRow(Shelf shelf, Map<UUID, List<UUID>> booksByShelf) {
        return new ShelfFileRow(
                shelf.getId(),
                shelf.getUserId(),
                shelf.getName(),
                shelf.getDescription(),
                shelf.getParentId(),
                shelf.getCoverUrl(),
                shelf.isPublic(),
                shelf.getSortOrder(),
                booksByShelf.getOrDefault(shelf.getId(), List.of()));
    }

    private String serialize(ShelfFileRow row) {
        try {
            return objectMapper.writeValueAsString(row);
        } catch (JsonProcessingException e) {
            throw new ServiceException("Failed to serialize shelf row: " + row.id(), e);
        }
    }

    private void writeLines(Path path, List<String> lines) {
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new ServiceException("Failed to write export file: " + path, e);
        }
    }

    private Path resolveOutputPath(UUID userId, String requestedFileName) {
        var fileName = requestedFileName != null && !requestedFileName.isBlank()
                ? sanitizeFileName(requestedFileName)
                : "shelves-%s-%s.jsonl".formatted(userId, LocalDateTime.now().format(FILE_TS));
        return resolveFilePath(fileName);
    }

    private Path resolveFilePath(String fileName) {
        try {
            var base = Path.of(storageDir).toAbsolutePath().normalize();
            var resolved = base.resolve(fileName).normalize();
            if (!resolved.startsWith(base)) {
                throw new InvalidRequestException("File path escapes storage directory");
            }
            return resolved;
        } catch (InvalidPathException e) {
            throw new InvalidRequestException("Invalid file path: " + fileName, e);
        }
    }

    private String sanitizeFileName(String value) {
        var name = value.trim();
        if (!name.matches("[A-Za-z0-9._-]+")) {
            throw new InvalidRequestException("File name can contain only letters, digits, dot, dash, underscore");
        }
        return name;
    }

    private record ShelfFileRow(
            UUID id,
            UUID userId,
            String name,
            String description,
            UUID parentId,
            String coverUrl,
            boolean isPublic,
            int sortOrder,
            List<UUID> bookIds
    ) {
    }
}
