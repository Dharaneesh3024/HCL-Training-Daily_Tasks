package com.dharan.rental.exception;

public class VehicleUnavailableException extends RentalException {

    private static final long serialVersionUID = 1L;

    public VehicleUnavailableException(String message) {
        super(message);
    }
}
