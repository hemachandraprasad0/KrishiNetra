package com.krishinetra.exception;

/**
 * Custom checked/unchecked exception for database operations (Advanced Java - custom exceptions).
 */
public class DatabaseException extends RuntimeException {
    public DatabaseException(String message) {
        super(message);
    }
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
