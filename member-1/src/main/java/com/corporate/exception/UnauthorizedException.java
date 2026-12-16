package com.corporate.exception;

/** Demonstrates: Custom authentication failure exception using super() chaining. */
public class UnauthorizedException extends CorporateException {

    public UnauthorizedException(String message) {
        // super() chaining to CorporateException
        super("UNAUTHORIZED", message);
    }
}
