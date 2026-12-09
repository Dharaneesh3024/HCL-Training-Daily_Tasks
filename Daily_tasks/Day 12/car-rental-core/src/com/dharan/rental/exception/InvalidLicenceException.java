package com.dharan.rental.exception;

public class InvalidLicenceException extends RentalException {

    private static final long serialVersionUID = 1L;

    public InvalidLicenceException(String message) {
        super(message);
    }
}
