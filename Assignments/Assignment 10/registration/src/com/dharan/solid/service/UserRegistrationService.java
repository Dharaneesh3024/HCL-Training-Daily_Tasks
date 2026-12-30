package com.dharan.solid.service;

import com.dharan.solid.model.User;
import com.dharan.solid.notification.EmailSender;
import com.dharan.solid.repository.UserRepository;
import com.dharan.solid.security.PasswordHasher;
import com.dharan.solid.validation.UserValidator;

public class UserRegistrationService {

    private final UserValidator validator;
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final EmailSender mail;

    public UserRegistrationService(UserValidator validator, UserRepository users, PasswordHasher hasher,
            EmailSender mail) {
        this.validator = validator;
        this.users = users;
        this.hasher = hasher;
        this.mail = mail;
    }

    public User register(String username, String email, String password) {
        validator.validate(username, email, password);
        if (users.findByUsername(username).isPresent()) {
            throw new IllegalStateException("username " + username + " is taken");
        }
        User user = User.builder(username, email).passwordHash(hasher.hash(password)).build();
        users.save(user);
        mail.send(email, "Welcome " + username, "Your account is ready.");
        return user;
    }
}
