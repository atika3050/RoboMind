package com.robomind.exception;

/**
 * Thrown when a file cannot be saved or loaded
 * (file missing, no permission, broken content, ...).
 *
 * OOP: our 3rd CUSTOM EXCEPTION. It keeps the ORIGINAL error as the "cause"
 * (exception chaining). So the user sees a friendly message, and the real
 * technical error is not lost.
 */
public class StorageException extends Exception {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}