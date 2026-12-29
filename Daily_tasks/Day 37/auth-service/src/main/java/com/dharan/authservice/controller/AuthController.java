package com.dharan.authservice.controller;

import com.dharan.authservice.dto.LoginRequest;
import com.dharan.authservice.dto.TokenResponse;
import com.dharan.authservice.dto.UserResponse;
import com.dharan.authservice.service.TokenService;
import com.dharan.authservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authentication;
    private final UserService users;
    private final TokenService tokens;

    public AuthController(AuthenticationManager authentication, UserService users, TokenService tokens) {
        this.authentication = authentication;
        this.users = users;
        this.tokens = tokens;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        authentication.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        return tokens.issue(users.byUsername(request.username()));
    }

    @GetMapping("/me")
    public UserResponse me(Authentication auth) {
        return UserResponse.of(users.byUsername(auth.getName()));
    }
}
