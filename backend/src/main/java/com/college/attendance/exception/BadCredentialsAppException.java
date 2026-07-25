package com.college.attendance.exception;

public class BadCredentialsAppException extends RuntimeException {
    public BadCredentialsAppException() {
        super("Invalid username or password");
    }
}
