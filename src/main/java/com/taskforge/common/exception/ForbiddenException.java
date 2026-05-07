package com.taskforge.common.exception;

/**
 * Thrown when the user is authenticated but not allowed to access a resource.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}