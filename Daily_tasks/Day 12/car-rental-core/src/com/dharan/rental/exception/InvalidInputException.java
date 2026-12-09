package com.dharan.rental.exception;

public class InvalidInputException extends RentalException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
