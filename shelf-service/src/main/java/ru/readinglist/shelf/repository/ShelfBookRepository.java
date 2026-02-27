package ru.readinglist.shelf.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.readinglist.shelf.entity.ShelfBook;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ShelfBookRepository extends JpaRepository<ShelfBook, UUID> {

    List<ShelfBook> findByShelfId(UUID shelfId);

    List<ShelfBook> findByShelfIdIn(Collection<UUID> shelfIds);

    boolean existsByShelfIdAndBookId(UUID shelfId, UUID bookId);

    void deleteByShelfIdAndBookId(UUID shelfId, UUID bookId);
}
