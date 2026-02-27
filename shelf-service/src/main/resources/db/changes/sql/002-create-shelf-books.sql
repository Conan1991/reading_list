--liquibase formatted sql

--changeset reading-list:002-create-shelf-books
CREATE TABLE shelf_schema.shelf_books
(
    id       UUID      NOT NULL PRIMARY KEY,
    shelf_id UUID      NOT NULL,
    book_id  UUID      NOT NULL,
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shelf_books_shelf FOREIGN KEY (shelf_id) REFERENCES shelf_schema.shelves (id) ON DELETE CASCADE,
    CONSTRAINT uk_shelf_books UNIQUE (shelf_id, book_id)
);

CREATE INDEX idx_shelf_books_shelf_id ON shelf_schema.shelf_books (shelf_id);
CREATE INDEX idx_shelf_books_book_id ON shelf_schema.shelf_books (book_id);
--rollback DROP TABLE shelf_schema.shelf_books;
