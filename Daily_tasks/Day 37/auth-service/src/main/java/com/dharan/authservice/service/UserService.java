package com.dharan.authservice.service;

import com.dharan.authservice.dto.CreateUserRequest;
import com.dharan.authservice.model.AppUser;
import com.dharan.authservice.repository.AppUserRepository;
import java.util.EnumSet;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public UserService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<AppUser> list() {
        return users.findAll();
    }

    @Transactional(readOnly = true)
    public AppUser byUsername(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No user " + username));
    }

    @Transactional
    public AppUser create(CreateUserRequest request) {
        if (users.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username " + request.username() + " is taken");
        }
        AppUser user = new AppUser(request.username(), encoder.encode(request.password()),
                request.customerId(), EnumSet.copyOf(request.roles()));
        return users.save(user);
    }
}
