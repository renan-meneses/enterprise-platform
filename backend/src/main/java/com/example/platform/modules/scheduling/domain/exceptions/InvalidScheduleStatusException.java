package com.example.platform.modules.scheduling.domain.exceptions;

public class InvalidScheduleStatusException extends RuntimeException {
    public InvalidScheduleStatusException(String message) {
        super(message);
    }
}
