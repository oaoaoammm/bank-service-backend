package com.olontsev.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String login) {
        super("User with id=" + login + "not found");
    }
}
