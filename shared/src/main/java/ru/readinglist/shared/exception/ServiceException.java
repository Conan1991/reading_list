package ru.readinglist.shared.exception;

/**
 * Base exception for all business-logic errors in the application.
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
