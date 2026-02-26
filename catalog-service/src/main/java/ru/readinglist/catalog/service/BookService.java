package ru.readinglist.catalog.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.readinglist.catalog.cache.BookCache;
import ru.readinglist.catalog.dto.BookResponse;
import ru.readinglist.catalog.dto.CreateBookRequest;
import ru.readinglist.catalog.kafka.BookEventProducer;
import ru.readinglist.catalog.mapper.BookMapper;
import ru.readinglist.catalog.repository.BookRepository;
import ru.readinglist.shared.event.BookCreatedEvent;
import ru.readinglist.shared.exception.EntityNotFoundException;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final BookEventProducer bookEventProducer;
    private final BookCache bookCache;

    @Transactional
    public BookResponse createBook(CreateBookRequest request) {
        var book = bookMapper.toEntity(request);
        var saved = bookRepository.save(book);
        var response = bookMapper.toResponse(saved);

        bookCache.put(response);

        bookEventProducer.publishBookCreated(
                new BookCreatedEvent(saved.getId(), saved.getTitle(), saved.getAuthor(),
                        saved.getCreatedByUserId(), saved.getCreatedAt()));

        return response;
    }

    public BookResponse getBookById(UUID id) {
        return bookCache.get(id).orElseGet(() -> {
            log.debug("Cache miss for bookId={}, loading from DB", id);
            var response = bookRepository.findById(id)
                    .map(bookMapper::toResponse)
                    .orElseThrow(() -> new EntityNotFoundException("Book", id));
            bookCache.put(response);
            return response;
        });
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(bookMapper::toResponse)
                .toList();
    }
}
