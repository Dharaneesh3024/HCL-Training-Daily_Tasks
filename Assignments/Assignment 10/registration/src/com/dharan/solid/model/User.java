package com.dharan.solid.model;

public class User {

    private final String username;
    private final String email;
    private final String passwordHash;
    private final String phone;
    private final String city;

    private User(Builder builder) {
        this.username = builder.username;
        this.email = builder.email;
        this.passwordHash = builder.passwordHash;
        this.phone = builder.phone;
        this.city = builder.city;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPhone() {
        return phone;
    }

    public String getCity() {
        return city;
    }

    public static Builder builder(String username, String email) {
        return new Builder(username, email);
    }

    public static class Builder {

        private final String username;
        private final String email;
        private String passwordHash;
        private String phone;
        private String city;

        private Builder(String username, String email) {
            this.username = username;
            this.email = email;
        }

        public Builder passwordHash(String passwordHash) {
            this.passwordHash = passwordHash;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public User build() {
            return new User(this);
        }
    }
}
