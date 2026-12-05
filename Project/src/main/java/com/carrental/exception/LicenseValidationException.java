package com.carrental.exception;

public class LicenseValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public LicenseValidationException(String message) {
        super(message);
    }
}
