package com.corporate.exception;

/** Demonstrates: Custom domain validation exception thrown by encapsulated setters. */
public class InvalidDomainDataException extends CorporateException {

    public InvalidDomainDataException(String message) {
        // super() chaining to CorporateException
        super("INVALID_DOMAIN_DATA", message);
    }
}
