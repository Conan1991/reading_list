--liquibase formatted sql

--changeset reading-list:003-seed-admin
INSERT INTO user_schema.users (id, username, email, password_hash, is_active, is_admin)
VALUES ('a0000000-0000-0000-0000-000000000001', 'admin', 'admin@readinglist.ru', 'admin123', TRUE, TRUE)
ON CONFLICT (username) DO NOTHING;
--rollback DELETE FROM user_schema.users WHERE id = 'a0000000-0000-0000-0000-000000000001';
