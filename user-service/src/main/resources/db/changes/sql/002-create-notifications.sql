--liquibase formatted sql

--changeset reading-list:002-create-notifications
CREATE TABLE user_schema.notifications
(
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL,
    type       VARCHAR(50) NOT NULL,
    message    TEXT        NOT NULL,
    is_read    BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
        REFERENCES user_schema.users (id) ON DELETE CASCADE
);

CREATE INDEX idx_notifications_user_id ON user_schema.notifications (user_id);
CREATE INDEX idx_notifications_user_is_read ON user_schema.notifications (user_id, is_read);
--rollback DROP TABLE user_schema.notifications;
