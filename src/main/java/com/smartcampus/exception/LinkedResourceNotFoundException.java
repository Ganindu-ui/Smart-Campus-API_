package com.smartcampus.exception;

/**
 * Thrown when a linked/referenced resource cannot be found.
 * For example, when a sensor references a roomId that does not exist,
 * or when a requested room/sensor ID is not in the data store.
 * Maps to HTTP 404 Not Found.
 */
public class LinkedResourceNotFoundException extends RuntimeException {

    public LinkedResourceNotFoundException(String message) {
        super(message);
    }
}
