package com.walkspring.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super("No user found in database: " + message);
    }
}
