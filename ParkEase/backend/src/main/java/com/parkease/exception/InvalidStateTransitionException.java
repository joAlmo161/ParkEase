package com.parkease.exception;

/** Thrown by a State object when an action is not allowed in the current status. Returned as HTTP 409. */
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
