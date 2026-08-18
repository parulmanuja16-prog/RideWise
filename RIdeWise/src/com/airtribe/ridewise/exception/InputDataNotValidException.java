package com.airtribe.ridewise.exception;

/**
 * General exception indicating the provided input data is invalid or inconsistent.
 */
public class InputDataNotValidException extends Exception {
    public InputDataNotValidException(String message) {
        super(message);
    }

}
