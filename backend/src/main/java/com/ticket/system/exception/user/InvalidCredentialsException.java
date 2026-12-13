package com.ticket.system.exception.user;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Enter valid password.");
    }
}
