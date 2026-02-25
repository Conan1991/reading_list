package ru.readinglist.shared.exception;

import java.util.UUID;

/**
 * Thrown when a requested entity does not exist.
 */
public class EntityNotFoundException extends ServiceException {

    public EntityNotFoundException(String entityName, UUID id) {
        super("%s with id '%s' not found".formatted(entityName, id));
    }

    public EntityNotFoundException(String message) {
        super(message);
    }
}
