package com.smartcampus.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Standardised error response model used by all exception mappers.
 * Ensures a consistent JSON error format across the entire API.
 */
public class ErrorResponse {

    @JsonProperty("status")
    private int status;

    @JsonProperty("error")
    private String error;

    @JsonProperty("message")
    private String message;

    // Default no-arg constructor required by Jackson
    public ErrorResponse() {
    }

    public ErrorResponse(int status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
    }

    // Getters and Setters
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ErrorResponse{status=" + status + ", error='" + error
                + "', message='" + message + "'}";
    }
}
