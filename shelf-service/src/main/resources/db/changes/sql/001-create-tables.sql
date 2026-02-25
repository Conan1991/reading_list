--liquibase formatted sql

--changeset reading-list:000-create-schema
CREATE SCHEMA IF NOT EXISTS shelf_schema;
--rollback DROP SCHEMA IF EXISTS shelf_schema;

--changeset reading-list:001-create-shelves
CREATE TABLE shelf_schema.shelves
(
    id          UUID         NOT NULL PRIMARY KEY,
    user_id     UUID         NOT NULL,
    parent_id   UUID,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    cover_url   VARCHAR(500),
    is_public   BOOLEAN      NOT NULL DEFAULT TRUE,
    sort_order  INTEGER      NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shelves_parent FOREIGN KEY (parent_id) REFERENCES shelf_schema.shelves (id) ON DELETE CASCADE
);

CREATE INDEX idx_shelves_user_id ON shelf_schema.shelves (user_id);
CREATE INDEX idx_shelves_parent_id ON shelf_schema.shelves (parent_id);
CREATE INDEX idx_shelves_user_parent ON shelf_schema.shelves (user_id, parent_id);
--rollback DROP TABLE shelf_schema.shelves;

--changeset reading-list:001-create-shelf-paths
CREATE TABLE shelf_schema.shelf_paths
(
    id          UUID    NOT NULL PRIMARY KEY,
    shelf_id    UUID    NOT NULL,
    ancestor_id UUID    NOT NULL,
    depth       INTEGER NOT NULL,
    CONSTRAINT fk_shelf_paths_shelf FOREIGN KEY (shelf_id) REFERENCES shelf_schema.shelves (id) ON DELETE CASCADE,
    CONSTRAINT fk_shelf_paths_ancestor FOREIGN KEY (ancestor_id) REFERENCES shelf_schema.shelves (id) ON DELETE CASCADE,
    CONSTRAINT uk_shelf_paths UNIQUE (shelf_id, ancestor_id)
);

CREATE INDEX idx_shelf_paths_ancestor ON shelf_schema.shelf_paths (ancestor_id);
CREATE INDEX idx_shelf_paths_shelf ON shelf_schema.shelf_paths (shelf_id);
--rollback DROP TABLE shelf_schema.shelf_paths;
