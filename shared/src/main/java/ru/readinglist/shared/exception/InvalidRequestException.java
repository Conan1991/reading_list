package ru.readinglist.shared.exception;

/**
 * Thrown when request input is semantically invalid.
 */
public class InvalidRequestException extends ServiceException {

    public InvalidRequestException(String message) {
        super(message);
    }

    public InvalidRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
