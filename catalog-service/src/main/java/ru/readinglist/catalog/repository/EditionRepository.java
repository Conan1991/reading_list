package ru.readinglist.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.readinglist.catalog.entity.Edition;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EditionRepository extends JpaRepository<Edition, UUID> {

    List<Edition> findByBookId(UUID bookId);

    Optional<Edition> findByIsbn(String isbn);
}
