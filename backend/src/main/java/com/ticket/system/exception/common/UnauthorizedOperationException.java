package com.ticket.system.exception.common;

public class UnauthorizedOperationException extends RuntimeException {

    public UnauthorizedOperationException() {
        super("You are not authorized to perform this action.");
    }
}
