package ru.readinglist.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.readinglist.catalog.dto.BookResponse;
import ru.readinglist.catalog.dto.CreateBookRequest;
import ru.readinglist.catalog.kafka.BookEventProducer;
import ru.readinglist.catalog.mapper.BookMapper;
import ru.readinglist.catalog.repository.BookRepository;
import ru.readinglist.shared.event.BookCreatedEvent;
import ru.readinglist.shared.exception.EntityNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final BookEventProducer bookEventProducer;

    @Transactional
    public BookResponse createBook(CreateBookRequest request) {
        var book = bookMapper.toEntity(request);
        var saved = bookRepository.save(book);

        bookEventProducer.publishBookCreated(
                new BookCreatedEvent(saved.getId(), saved.getTitle(), saved.getAuthor(),
                        saved.getCreatedByUserId(), saved.getCreatedAt()));

        return bookMapper.toResponse(saved);
    }

    public BookResponse getBookById(UUID id) {
        return bookRepository.findById(id)
                .map(bookMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Book", id));
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(bookMapper::toResponse)
                .toList();
    }
}
