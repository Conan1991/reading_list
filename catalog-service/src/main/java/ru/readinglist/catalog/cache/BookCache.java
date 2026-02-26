package ru.readinglist.catalog.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.readinglist.catalog.dto.BookResponse;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory book cache backed by ConcurrentHashMap (java.util.concurrent).
 * Stores reference data to reduce DB round-trips on repeated reads.
 */
@Slf4j
@Component
public class BookCache {

    private final ConcurrentHashMap<UUID, BookResponse> store = new ConcurrentHashMap<>();

    public Optional<BookResponse> get(UUID id) {
        var result = Optional.ofNullable(store.get(id));
        if (result.isPresent()) {
            log.debug("Cache hit: bookId={}", id);
        }
        return result;
    }

    public void put(BookResponse book) {
        store.put(book.id(), book);
        log.debug("Cache put: bookId={}, size={}", book.id(), store.size());
    }

    public void evict(UUID id) {
        store.remove(id);
        log.debug("Cache evict: bookId={}", id);
    }

    public int size() {
        return store.size();
    }
}
