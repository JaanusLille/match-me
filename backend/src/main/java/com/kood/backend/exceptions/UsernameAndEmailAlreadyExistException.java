package com.jaanus.backend.exceptions;

public class UsernameAndEmailAlreadyExistException extends RuntimeException {
    public UsernameAndEmailAlreadyExistException(String message) {
        super(message);
    }
}