package com.enterprise.order.exception;

import java.time.OffsetDateTime;
import java.util.List;

public class ApiError {
    private final OffsetDateTime timestamp = OffsetDateTime.now();
    private int status;
    private String message;
    private String path;
    private List<String> validationErrors;

    public OffsetDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public List<String> getValidationErrors() { return validationErrors; }
    public void setValidationErrors(List<String> validationErrors) { this.validationErrors = validationErrors; }
}
