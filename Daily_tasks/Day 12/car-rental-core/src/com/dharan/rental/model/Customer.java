package com.dharan.rental.model;

import java.util.Optional;

public class Customer {

    private final int id;
    private final String name;
    private final String phone;
    private DrivingLicence licence;

    public Customer(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Optional<DrivingLicence> getLicence() {
        return Optional.ofNullable(licence);
    }

    public void setLicence(DrivingLicence licence) {
        this.licence = licence;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name;
    }
}
