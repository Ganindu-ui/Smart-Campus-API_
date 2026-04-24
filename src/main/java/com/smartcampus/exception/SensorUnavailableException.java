package com.smartcampus.exception;

/**
 * Thrown when an operation is attempted on a sensor that is currently unavailable.
 * For example, trying to post a reading to a sensor with status "Inactive".
 * Maps to HTTP 409 Conflict.
 */
public class SensorUnavailableException extends RuntimeException {

    public SensorUnavailableException(String message) {
        super(message);
    }
}
