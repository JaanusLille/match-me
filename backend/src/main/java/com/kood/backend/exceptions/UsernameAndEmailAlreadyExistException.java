package com.kood.backend.exceptions;

public class UsernameAndEmailAlreadyExistException extends RuntimeException {
    public UsernameAndEmailAlreadyExistException(String message) {
        super(message);
    }
}