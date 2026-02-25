package ru.readinglist.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.readinglist.catalog.entity.ApprovalStatus;
import ru.readinglist.catalog.entity.Book;

import java.util.List;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByApprovalStatus(ApprovalStatus approvalStatus);
}
