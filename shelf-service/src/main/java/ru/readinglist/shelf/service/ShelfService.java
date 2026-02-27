package ru.readinglist.shelf.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.readinglist.shared.exception.EntityNotFoundException;
import ru.readinglist.shared.exception.InvalidRequestException;
import ru.readinglist.shelf.client.UserServiceClient;
import ru.readinglist.shelf.dto.CreateShelfRequest;
import ru.readinglist.shelf.dto.ShelfResponse;
import ru.readinglist.shelf.entity.ShelfBook;
import ru.readinglist.shelf.mapper.ShelfMapper;
import ru.readinglist.shelf.repository.ShelfBookRepository;
import ru.readinglist.shelf.repository.ShelfRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShelfService {

    private final ShelfRepository shelfRepository;
    private final ShelfBookRepository shelfBookRepository;
    private final ShelfMapper shelfMapper;
    private final UserServiceClient userServiceClient;

    @Transactional
    public ShelfResponse createShelf(CreateShelfRequest request) {
        userServiceClient.getUserById(request.userId());

        if (request.parentId() != null) {
            shelfRepository.findById(request.parentId())
                    .orElseThrow(() -> new EntityNotFoundException("Parent shelf", request.parentId()));
        }

        var shelf = shelfMapper.toEntity(request);
        return shelfMapper.toResponse(shelfRepository.save(shelf));
    }

    public ShelfResponse getShelfById(UUID id) {
        return shelfRepository.findById(id)
                .map(shelfMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Shelf", id));
    }

    public List<ShelfResponse> getShelfsByUserId(UUID userId) {
        return shelfRepository.findByUserId(userId).stream()
                .map(shelfMapper::toResponse)
                .toList();
    }

    public List<UUID> getBooksOnShelf(UUID shelfId) {
        ensureShelfExists(shelfId);
        return shelfBookRepository.findByShelfId(shelfId).stream()
                .map(ShelfBook::getBookId)
                .toList();
    }

    @Transactional
    public void addBookToShelf(UUID shelfId, UUID bookId) {
        ensureShelfExists(shelfId);
        if (shelfBookRepository.existsByShelfIdAndBookId(shelfId, bookId)) {
            throw new InvalidRequestException(
                    "Book %s is already on shelf %s".formatted(bookId, shelfId));
        }
        shelfBookRepository.save(ShelfBook.builder()
                .shelfId(shelfId)
                .bookId(bookId)
                .build());
    }

    @Transactional
    public void removeBookFromShelf(UUID shelfId, UUID bookId) {
        ensureShelfExists(shelfId);
        shelfBookRepository.deleteByShelfIdAndBookId(shelfId, bookId);
    }

    private void ensureShelfExists(UUID shelfId) {
        if (!shelfRepository.existsById(shelfId)) {
            throw new EntityNotFoundException("Shelf", shelfId);
        }
    }
}
