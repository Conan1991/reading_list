package ru.readinglist.shared.exception;

/**
 * Thrown when an upstream microservice is unreachable.
 */
public class ServiceUnavailableException extends ServiceException {

    public ServiceUnavailableException(String serviceName) {
        super("Service '%s' is unavailable".formatted(serviceName));
    }

    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super("Service '%s' is unavailable".formatted(serviceName), cause);
    }
}
