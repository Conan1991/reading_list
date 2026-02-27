package ru.readinglist.shelf.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.readinglist.shared.exception.InvalidRequestException;
import ru.readinglist.shelf.entity.Shelf;
import ru.readinglist.shelf.entity.ShelfBook;
import ru.readinglist.shelf.repository.ShelfBookRepository;
import ru.readinglist.shelf.repository.ShelfRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShelfFileServiceTest {

    @Mock
    private ShelfRepository shelfRepository;

    @Mock
    private ShelfBookRepository shelfBookRepository;

    private ShelfFileService shelfFileService;

    @TempDir
    Path tempDir;

    private static final UUID USER_ID   = UUID.fromString("a0000000-0000-0000-0000-000000000001");
    private static final UUID SHELF_1   = UUID.fromString("11111111-0000-0000-0000-000000000001");
    private static final UUID SHELF_2   = UUID.fromString("22222222-0000-0000-0000-000000000002");
    private static final UUID BOOK_1    = UUID.fromString("b0000000-0000-0000-0000-000000000001");
    private static final UUID BOOK_2    = UUID.fromString("b0000000-0000-0000-0000-000000000002");
    private static final UUID BOOK_3    = UUID.fromString("b0000000-0000-0000-0000-000000000003");
    private static final UUID BOOK_4    = UUID.fromString("b0000000-0000-0000-0000-000000000004");
    private static final UUID BOOK_5    = UUID.fromString("b0000000-0000-0000-0000-000000000005");

    @BeforeEach
    void setUp() {
        shelfFileService = new ShelfFileService(shelfRepository, shelfBookRepository, new ObjectMapper());
        ReflectionTestUtils.setField(shelfFileService, "storageDir", tempDir.toString());
    }

    @Test
    void export_twoShelvesWithBooks_writesCorrectJsonl() throws Exception {
        var fiction    = shelf(SHELF_1, "Фантастика",       null);
        var programing = shelf(SHELF_2, "Программирование", SHELF_1);

        when(shelfRepository.findByUserId(USER_ID)).thenReturn(List.of(fiction, programing));
        when(shelfBookRepository.findByShelfIdIn(any())).thenReturn(List.of(
                shelfBook(SHELF_1, BOOK_1),
                shelfBook(SHELF_1, BOOK_2),
                shelfBook(SHELF_1, BOOK_3),
                shelfBook(SHELF_2, BOOK_4),
                shelfBook(SHELF_2, BOOK_5)
        ));

        var response = shelfFileService.exportShelvesToFile(USER_ID, "export.jsonl");

        assertThat(response.exportedCount()).isEqualTo(2);
        assertThat(response.fileName()).isEqualTo("export.jsonl");
        assertThat(response.filePath()).contains(tempDir.toString());

        var lines = Files.readAllLines(tempDir.resolve("export.jsonl"));
        assertThat(lines).hasSize(2);

        var row1 = parse(lines.getFirst());
        assertThat(row1.get("name").asText()).isEqualTo("Фантастика");
        assertThat(row1.get("parentId").isNull()).isTrue();
        assertThat(bookIds(row1)).containsExactlyInAnyOrder(BOOK_1, BOOK_2, BOOK_3);

        var row2 = parse(lines.get(1));
        assertThat(row2.get("name").asText()).isEqualTo("Программирование");
        assertThat(row2.get("parentId").asText()).isEqualTo(SHELF_1.toString());
        assertThat(bookIds(row2)).containsExactlyInAnyOrder(BOOK_4, BOOK_5);
    }

    @Test
    void export_noShelves_createsEmptyFile() throws Exception {
        when(shelfRepository.findByUserId(USER_ID)).thenReturn(List.of());

        var response = shelfFileService.exportShelvesToFile(USER_ID, "empty.jsonl");

        assertThat(response.exportedCount()).isZero();
        assertThat(Files.readAllLines(tempDir.resolve("empty.jsonl"))).isEmpty();
        verifyNoInteractions(shelfBookRepository);
    }

    @Test
    void export_shelfWithNoBooks_bookIdsIsEmpty() throws Exception {
        when(shelfRepository.findByUserId(USER_ID)).thenReturn(List.of(shelf(SHELF_1, "Читать потом", null)));
        when(shelfBookRepository.findByShelfIdIn(any())).thenReturn(List.of());

        shelfFileService.exportShelvesToFile(USER_ID, "no-books.jsonl");

        var node = parse(Files.readAllLines(tempDir.resolve("no-books.jsonl")).getFirst());
        assertThat(node.get("bookIds")).isEmpty();
    }

    @Test
    void export_nullFileName_generatesTimestampedName() {
        when(shelfRepository.findByUserId(USER_ID)).thenReturn(List.of());

        var response = shelfFileService.exportShelvesToFile(USER_ID, null);

        assertThat(response.fileName()).startsWith("shelves-" + USER_ID);
        assertThat(Files.exists(tempDir.resolve(response.fileName()))).isTrue();
    }

    @Test
    void export_customFileName_usesProvidedName() {
        when(shelfRepository.findByUserId(USER_ID)).thenReturn(List.of(shelf(SHELF_1, "Классика", null)));
        when(shelfBookRepository.findByShelfIdIn(any())).thenReturn(List.of());

        var response = shelfFileService.exportShelvesToFile(USER_ID, "my-shelves.jsonl");

        assertThat(response.fileName()).isEqualTo("my-shelves.jsonl");
        assertThat(Files.exists(tempDir.resolve("my-shelves.jsonl"))).isTrue();
    }

    @Test
    void export_overwritesExistingFile() throws Exception {
        when(shelfRepository.findByUserId(USER_ID))
                .thenReturn(List.of(shelf(SHELF_1, "Первый экспорт", null)))
                .thenReturn(List.of());
        when(shelfBookRepository.findByShelfIdIn(any())).thenReturn(List.of());

        shelfFileService.exportShelvesToFile(USER_ID, "rewrite.jsonl");
        shelfFileService.exportShelvesToFile(USER_ID, "rewrite.jsonl");

        assertThat(Files.readAllLines(tempDir.resolve("rewrite.jsonl"))).isEmpty();
    }

    @Test
    void export_fileNameWithSlash_throwsInvalidRequestException() {
        assertThatThrownBy(() -> shelfFileService.exportShelvesToFile(USER_ID, "../escape.jsonl"))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("File name can contain only letters");
    }

    @Test
    void export_fileNameWithSpaces_throwsInvalidRequestException() {
        assertThatThrownBy(() -> shelfFileService.exportShelvesToFile(USER_ID, "my shelves.jsonl"))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("File name can contain only letters");
    }

    @Test
    void export_eachShelfRowContainsId() throws Exception {
        when(shelfRepository.findByUserId(USER_ID)).thenReturn(List.of(shelf(SHELF_1, "Техлит", null)));
        when(shelfBookRepository.findByShelfIdIn(any())).thenReturn(List.of());

        shelfFileService.exportShelvesToFile(USER_ID, "ids.jsonl");

        var node = parse(Files.readAllLines(tempDir.resolve("ids.jsonl")).getFirst());
        assertThat(UUID.fromString(node.get("id").asText())).isEqualTo(SHELF_1);
        assertThat(UUID.fromString(node.get("userId").asText())).isEqualTo(USER_ID);
    }

    private Shelf shelf(UUID id, String name, UUID parentId) {
        return Shelf.builder()
                .id(id)
                .userId(USER_ID)
                .name(name)
                .parentId(parentId)
                .isPublic(true)
                .sortOrder(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private ShelfBook shelfBook(UUID shelfId, UUID bookId) {
        return ShelfBook.builder()
                .id(UUID.randomUUID())
                .shelfId(shelfId)
                .bookId(bookId)
                .build();
    }

    private JsonNode parse(String json) throws Exception {
        return new ObjectMapper().readTree(json);
    }

    private List<UUID> bookIds(JsonNode row) {
        var result = new ArrayList<UUID>();
        row.get("bookIds").forEach(n -> result.add(UUID.fromString(n.asText())));
        return result;
    }
}
