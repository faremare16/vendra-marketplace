package com.vendra.backend.exception;

public class RecourseNotFoundException extends RuntimeException {
    public RecourseNotFoundException(String message) {
        super(message);
    }
}
