package com.utown.utown_backend.exception;

public class UserNotFoundException extends RuntimeException {


    public UserNotFoundException(Long userId) {
        super("User not found with ID: " + userId);
    }

    public UserNotFoundException(String message) {
        super(message);
    }


}
