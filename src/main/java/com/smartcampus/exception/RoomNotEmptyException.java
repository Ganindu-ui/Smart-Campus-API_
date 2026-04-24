package com.smartcampus.exception;

/**
 * Thrown when an attempt is made to delete a room that still has sensors assigned.
 * The room must be emptied of all sensors before it can be deleted.
 * Maps to HTTP 409 Conflict.
 */
public class RoomNotEmptyException extends RuntimeException {

    public RoomNotEmptyException(String message) {
        super(message);
    }
}
