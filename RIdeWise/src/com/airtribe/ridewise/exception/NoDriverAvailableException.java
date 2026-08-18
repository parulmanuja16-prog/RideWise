package com.airtribe.ridewise.exception;

/**
 * Exception thrown when no suitable driver is available to fulfil a ride request.
 */
public class NoDriverAvailableException extends Exception {
    public NoDriverAvailableException(String message) {
        super(message);
    }

}
