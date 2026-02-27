package ru.readinglist.catalog.cache;

import lombok.extern.slf4j.Slf4j;
import ru.readinglist.catalog.dto.BookResponse;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Abstract in-memory book cache. Subclasses supply the backing Map implementation.
 * All cache logic lives here; Spring injects whichever subclass is annotated @Primary.
 */
@Slf4j
public abstract class BookCache {

    private final Map<UUID, BookResponse> store;

    protected BookCache(Map<UUID, BookResponse> store) {
        this.store = store;
    }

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
