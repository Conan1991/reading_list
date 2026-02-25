--liquibase formatted sql

--changeset reading-list:000-create-schema
CREATE SCHEMA IF NOT EXISTS user_schema;
--rollback DROP SCHEMA IF EXISTS user_schema;

--changeset reading-list:001-create-users
CREATE TABLE user_schema.users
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

CREATE INDEX idx_users_email ON user_schema.users (email);
CREATE INDEX idx_users_username ON user_schema.users (username);
--rollback DROP TABLE user_schema.users;

--changeset reading-list:001-create-user-profiles
CREATE TABLE user_schema.user_profiles
(
    id           UUID PRIMARY KEY,
    user_id      UUID      NOT NULL,
    display_name VARCHAR(100),
    avatar_url   VARCHAR(500),
    bio          TEXT,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES user_schema.users (id) ON DELETE CASCADE
);
--rollback DROP TABLE user_schema.user_profiles;
