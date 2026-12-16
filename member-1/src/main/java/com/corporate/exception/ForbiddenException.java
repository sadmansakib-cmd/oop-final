package com.corporate.exception;

/** Demonstrates: Custom role-authorization failure exception using super() chaining. */
public class ForbiddenException extends CorporateException {

    public ForbiddenException(String message) {
        // super() chaining to CorporateException
        super("FORBIDDEN", message);
    }
}
