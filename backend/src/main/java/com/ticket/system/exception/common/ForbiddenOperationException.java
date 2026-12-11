package com.ticket.system.exception.common;

public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException() {
        super("Access forbidden.");
    }

    public ForbiddenOperationException(String message) {
        super(message);
    }
}
