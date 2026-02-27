-- =============================================
-- USER MODULE
-- =============================================

CREATE TABLE users
(
    id            UUID PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    is_admin      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE user_profiles
(
    id           UUID PRIMARY KEY,
    user_id      UUID      NOT NULL,
    display_name VARCHAR(100),
    avatar_url   VARCHAR(500),
    bio          TEXT,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_user_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_users_username ON users (username);

-- =============================================
-- CATALOG MODULE
-- =============================================

CREATE TABLE books
(
    id                 UUID PRIMARY KEY,
    title              VARCHAR(500) NOT NULL,
    author             VARCHAR(255) NOT NULL,
    description        TEXT,
    approval_status    VARCHAR(20)  NOT NULL DEFAULT 'APPROVED', -- PENDING, APPROVED, REJECTED
    created_by_user_id UUID,                                     -- who added the book (NULL = system/admin)
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_books_approval_status CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

CREATE TABLE editions
(
    id               UUID PRIMARY KEY,
    book_id          UUID        NOT NULL,
    publication_year INTEGER,
    language         VARCHAR(10) NOT NULL DEFAULT 'en',
    isbn             VARCHAR(20),
    cover_url        VARCHAR(500),
    page_count       INTEGER,
    publisher        VARCHAR(255),
    format           VARCHAR(20), -- HARDCOVER, PAPERBACK, EBOOK, AUDIOBOOK
    created_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_editions_book FOREIGN KEY (book_id) REFERENCES books (id) ON DELETE CASCADE,
    CONSTRAINT chk_editions_year CHECK (publication_year IS NULL OR publication_year > 0),
    CONSTRAINT chk_editions_pages CHECK (page_count IS NULL OR page_count > 0)
);

CREATE INDEX idx_books_title ON books (title);
CREATE INDEX idx_books_author ON books (author);
CREATE INDEX idx_books_approval_status ON books (approval_status);
CREATE INDEX idx_editions_book_id ON editions (book_id);
CREATE INDEX idx_editions_isbn ON editions (isbn);
CREATE INDEX idx_editions_language ON editions (language);


-- =============================================
-- SHELF MODULE
-- =============================================

CREATE TABLE shelves
(
    id          UUID PRIMARY KEY,
    user_id     UUID         NOT NULL, -- owner (no FK - isolated module)
    parent_id   UUID,                  -- self-reference for hierarchy
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    cover_url   VARCHAR(500),
    is_public   BOOLEAN      NOT NULL DEFAULT TRUE,
    sort_order  INTEGER      NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shelves_parent FOREIGN KEY (parent_id) REFERENCES shelves (id) ON DELETE CASCADE
);

-- Materialized path for efficient tree queries (optional, for performance)
CREATE TABLE shelf_paths
(
    id          UUID PRIMARY KEY,
    shelf_id    UUID    NOT NULL,
    ancestor_id UUID    NOT NULL,
    depth       INTEGER NOT NULL,

    CONSTRAINT fk_shelf_paths_shelf FOREIGN KEY (shelf_id) REFERENCES shelves (id) ON DELETE CASCADE,
    CONSTRAINT fk_shelf_paths_ancestor FOREIGN KEY (ancestor_id) REFERENCES shelves (id) ON DELETE CASCADE,
    CONSTRAINT uk_shelf_paths UNIQUE (shelf_id, ancestor_id)
);

CREATE INDEX idx_shelves_user_id ON shelves (user_id);
CREATE INDEX idx_shelves_parent_id ON shelves (parent_id);
CREATE INDEX idx_shelves_user_parent ON shelves (user_id, parent_id);
CREATE INDEX idx_shelf_paths_ancestor ON shelf_paths (ancestor_id);
CREATE INDEX idx_shelf_paths_shelf ON shelf_paths (shelf_id);

-- =============================================
-- LIBRARY MODULE
-- =============================================

-- User's book in their library
CREATE TABLE user_books
(
    id           UUID PRIMARY KEY,
    user_id      UUID        NOT NULL, -- no FK - isolated
    edition_id   UUID        NOT NULL, -- no FK - isolated
    status       VARCHAR(20) NOT NULL DEFAULT 'WANT_TO_READ',
    rating       INTEGER,
    times_read   INTEGER     NOT NULL DEFAULT 0,
    current_page INTEGER     NOT NULL DEFAULT 0,
    target_date  DATE,                 -- "read until" date
    is_favorite  BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_user_books_user_edition UNIQUE (user_id, edition_id),
    CONSTRAINT chk_user_books_status CHECK (status IN ('WANT_TO_READ', 'READING', 'READ', 'ON_HOLD', 'DROPPED')),
    CONSTRAINT chk_user_books_rating CHECK (rating IS NULL OR (rating >= 1 AND rating <= 10)),
    CONSTRAINT chk_user_books_times_read CHECK (times_read >= 0),
    CONSTRAINT chk_user_books_current_page CHECK (current_page >= 0)
);

-- M:N relationship: user book can be on multiple shelves
CREATE TABLE user_book_shelves
(
    id           UUID PRIMARY KEY,
    user_book_id UUID      NOT NULL,
    shelf_id     UUID      NOT NULL, -- no FK - isolated
    added_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_book_shelves_user_book FOREIGN KEY (user_book_id) REFERENCES user_books (id) ON DELETE CASCADE,
    CONSTRAINT uk_user_book_shelves UNIQUE (user_book_id, shelf_id)
);

-- Reading sessions (track multiple reads of same book)
CREATE TABLE reading_sessions
(
    id           UUID PRIMARY KEY,
    user_book_id UUID      NOT NULL,
    started_at   DATE,
    finished_at  DATE,
    rating       INTEGER,
    notes        TEXT,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reading_sessions_user_book FOREIGN KEY (user_book_id) REFERENCES user_books (id) ON DELETE CASCADE,
    CONSTRAINT chk_reading_sessions_rating CHECK (rating IS NULL OR (rating >= 1 AND rating <= 10)),
    CONSTRAINT chk_reading_sessions_dates CHECK (finished_at IS NULL OR started_at IS NULL OR finished_at >= started_at)
);

-- Custom note blocks (user-defined categories like "Quotes", "Characters", etc.)
CREATE TABLE note_blocks
(
    id           UUID PRIMARY KEY,
    user_book_id UUID         NOT NULL,
    title        VARCHAR(255) NOT NULL,
    color        VARCHAR(7), -- hex color like #FF5733
    sort_order   INTEGER      NOT NULL DEFAULT 0,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_note_blocks_user_book FOREIGN KEY (user_book_id) REFERENCES user_books (id) ON DELETE CASCADE
);

-- Individual notes within blocks
CREATE TABLE notes
(
    id            UUID PRIMARY KEY,
    note_block_id UUID      NOT NULL,
    content       TEXT      NOT NULL,
    page_number   INTEGER,
    sort_order    INTEGER   NOT NULL DEFAULT 0,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notes_note_block FOREIGN KEY (note_block_id) REFERENCES note_blocks (id) ON DELETE CASCADE,
    CONSTRAINT chk_notes_page_number CHECK (page_number IS NULL OR page_number > 0)
);

-- Reading progress log (optional - for tracking daily progress)
CREATE TABLE reading_progress
(
    id           UUID PRIMARY KEY,
    user_book_id UUID      NOT NULL,
    pages_read   INTEGER   NOT NULL,
    logged_at    DATE      NOT NULL DEFAULT CURRENT_DATE,
    notes        TEXT,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reading_progress_user_book FOREIGN KEY (user_book_id) REFERENCES user_books (id) ON DELETE CASCADE,
    CONSTRAINT chk_reading_progress_pages CHECK (pages_read > 0)
);

-- Indexes
CREATE INDEX idx_user_books_user_id ON user_books (user_id);
CREATE INDEX idx_user_books_edition_id ON user_books (edition_id);
CREATE INDEX idx_user_books_status ON user_books (status);
CREATE INDEX idx_user_books_user_status ON user_books (user_id, status);
CREATE INDEX idx_user_books_rating ON user_books (rating);
CREATE INDEX idx_user_books_target_date ON user_books (target_date);

CREATE INDEX idx_user_book_shelves_shelf_id ON user_book_shelves (shelf_id);
CREATE INDEX idx_user_book_shelves_user_book_id ON user_book_shelves (user_book_id);

CREATE INDEX idx_reading_sessions_user_book_id ON reading_sessions (user_book_id);
CREATE INDEX idx_reading_sessions_finished_at ON reading_sessions (finished_at);

CREATE INDEX idx_note_blocks_user_book_id ON note_blocks (user_book_id);
CREATE INDEX idx_notes_note_block_id ON notes (note_block_id);
CREATE INDEX idx_reading_progress_user_book_id ON reading_progress (user_book_id);
CREATE INDEX idx_reading_progress_logged_at ON reading_progress (logged_at);