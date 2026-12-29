package com.dharan.authservice.controller;

import com.dharan.authservice.dto.LoginRequest;
import com.dharan.authservice.dto.LogoutRequest;
import com.dharan.authservice.dto.RefreshRequest;
import com.dharan.authservice.dto.TokenResponse;
import com.dharan.authservice.dto.UserResponse;
import com.dharan.authservice.service.TokenService;
import com.dharan.authservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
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

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return tokens.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestBody(required = false) LogoutRequest request) {
        String accessToken = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7).trim()
                : null;
        String refreshToken = request != null ? request.refreshToken() : null;
        tokens.revoke(accessToken, refreshToken);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public UserResponse me(Authentication auth) {
        return UserResponse.of(users.byUsername(auth.getName()));
    }
}
