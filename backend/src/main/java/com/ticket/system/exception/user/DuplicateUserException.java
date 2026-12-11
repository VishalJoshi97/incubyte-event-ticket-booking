package com.ticket.system.exception.user;

public class DuplicateUserException extends RuntimeException {

    public DuplicateUserException(String field) {
        super(field + " already exists.");
    }
}