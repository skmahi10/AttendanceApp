package com.college.attendance.exception;

public class ForbiddenAppException extends RuntimeException {
    public ForbiddenAppException(String message) {
        super(message);
    }
}
