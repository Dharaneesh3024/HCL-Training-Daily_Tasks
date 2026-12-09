package com.dharan.rental.exception;

public class NotFoundException extends RentalException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
