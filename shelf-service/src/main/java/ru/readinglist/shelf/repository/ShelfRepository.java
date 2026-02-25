package ru.readinglist.shelf.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.readinglist.shelf.entity.Shelf;

import java.util.List;
import java.util.UUID;

public interface ShelfRepository extends JpaRepository<Shelf, UUID> {

    List<Shelf> findByUserId(UUID userId);

    List<Shelf> findByUserIdAndParentIdIsNull(UUID userId);
}
