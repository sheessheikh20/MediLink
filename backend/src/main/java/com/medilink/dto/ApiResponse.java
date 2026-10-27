package com.medilink.dto;

import java.time.Instant;
import java.util.List;

public class ApiResponse<T> {
    private int status;
    private String message;
    private T data;
    private Instant timestamp;
    private List<String> errors;

    public ApiResponse() {
        this.timestamp = Instant.now();
    }

    public ApiResponse(int status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now();
    }

    public ApiResponse(int status, String message, T data, List<String> errors) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now();
        this.errors = errors;
    }

    // Getters and Setters
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
}
