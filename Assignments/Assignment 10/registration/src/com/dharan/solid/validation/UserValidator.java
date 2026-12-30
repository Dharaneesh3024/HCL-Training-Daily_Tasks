package com.dharan.solid.validation;

import java.util.ArrayList;
import java.util.List;

public class UserValidator {

    public void validate(String username, String email, String password) {
        List<String> errors = new ArrayList<>();
        if (username == null || username.length() < 3) {
            errors.add("username must have at least 3 characters");
        }
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            errors.add("email is not valid");
        }
        if (password == null || password.length() < 8) {
            errors.add("password must have at least 8 characters");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(", ", errors));
        }
    }
}
