package com.example.jobconnect.exception;


public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException() {
        super("USER_404", "User not found");
    }
}
