package com.corporate.exception;

/** Demonstrates: Custom exception inheritance and super() constructor chaining for missing entities. */
public class ResourceNotFoundException extends CorporateException {

    public ResourceNotFoundException(String message) {
        // super() chaining to CorporateException
        super("NOT_FOUND", message);
    }
}
