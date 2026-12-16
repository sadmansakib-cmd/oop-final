package com.corporate.exception;

/** Demonstrates: Inheritance and custom runtime exception hierarchy base class. */
public abstract class CorporateException extends RuntimeException {

    private final String errorCode;

    protected CorporateException(String errorCode, String message) {
        // super() chaining to RuntimeException constructor
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return this.errorCode;
    }
}
