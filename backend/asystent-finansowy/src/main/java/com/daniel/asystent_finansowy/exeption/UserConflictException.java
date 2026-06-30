package com.daniel.asystent_finansowy.exeption;

public class UserConflictException extends RuntimeException {
    public UserConflictException(String message) {
        super(message);
    }
}
