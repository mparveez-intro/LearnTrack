package com.airtribe.learntrack.exception;

/**
 * Thrown when user-supplied data fails validation
 * (blank names, bad email, non-numeric IDs, invalid operations, etc.).
 */
public class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }
}
