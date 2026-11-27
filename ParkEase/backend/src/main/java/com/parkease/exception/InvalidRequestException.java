package com.parkease.exception;

/** Bad input from the client. Returned as HTTP 400. */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
