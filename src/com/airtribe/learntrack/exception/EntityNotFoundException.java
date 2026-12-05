package com.airtribe.learntrack.exception;

/**
 * Thrown when a Student, Course or Enrollment with a given ID does not exist.
 */
public class EntityNotFoundException extends Exception {

    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String entityName, int id) {
        super(entityName + " with ID " + id + " was not found.");
    }
}
