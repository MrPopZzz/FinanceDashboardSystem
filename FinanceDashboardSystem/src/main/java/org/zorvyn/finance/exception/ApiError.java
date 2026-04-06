package org.zorvyn.finance.exception;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;

@Getter
public class ApiError {

	private final int status;
    private final String error;
    private final String message;
    private final List<String> details;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime timestamp;

    // For single message errors
    public ApiError(int status, String error, String message) {
        this.status    = status;
        this.error     = error;
        this.message   = message;
        this.details   = null;
        this.timestamp = LocalDateTime.now();
    }

    // For validation errors with multiple field messages
    public ApiError(int status, String error, String message, List<String> details) {
        this.status    = status;
        this.error     = error;
        this.message   = message;
        this.details   = details;
        this.timestamp = LocalDateTime.now();
    }
}
