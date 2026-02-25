package ru.readinglist.shared.exception;

/**
 * Thrown when attempting to create an entity that already exists.
 */
public class DuplicateEntityException extends ServiceException {

    public DuplicateEntityException(String message) {
        super(message);
    }
}
