--liquibase formatted sql

--changeset reading-list:000-create-schema
CREATE SCHEMA IF NOT EXISTS catalog_schema;
--rollback DROP SCHEMA IF EXISTS catalog_schema;

--changeset reading-list:001-create-books
CREATE TABLE catalog_schema.books
(
    id                 UUID PRIMARY KEY,
    title              VARCHAR(500) NOT NULL,
    author             VARCHAR(255) NOT NULL,
    description        TEXT,
    approval_status    VARCHAR(20)  NOT NULL DEFAULT 'APPROVED',
    created_by_user_id UUID,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_books_approval_status CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

CREATE INDEX idx_books_title ON catalog_schema.books (title);
CREATE INDEX idx_books_author ON catalog_schema.books (author);
CREATE INDEX idx_books_approval_status ON catalog_schema.books (approval_status);
--rollback DROP TABLE catalog_schema.books;

--changeset reading-list:001-create-editions
CREATE TABLE catalog_schema.editions
(
    id               UUID PRIMARY KEY,
    book_id          UUID        NOT NULL,
    publication_year INTEGER,
    language         VARCHAR(10) NOT NULL DEFAULT 'en',
    isbn             VARCHAR(20),
    cover_url        VARCHAR(500),
    page_count       INTEGER,
    publisher        VARCHAR(255),
    format           VARCHAR(20),
    created_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_editions_book FOREIGN KEY (book_id) REFERENCES catalog_schema.books (id) ON DELETE CASCADE,
    CONSTRAINT chk_editions_year CHECK (publication_year IS NULL OR publication_year > 0),
    CONSTRAINT chk_editions_pages CHECK (page_count IS NULL OR page_count > 0)
);

CREATE INDEX idx_editions_book_id ON catalog_schema.editions (book_id);
CREATE INDEX idx_editions_isbn ON catalog_schema.editions (isbn);
CREATE INDEX idx_editions_language ON catalog_schema.editions (language);
--rollback DROP TABLE catalog_schema.editions;
