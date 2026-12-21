package com.dharan.securitylab.controller;

import com.dharan.securitylab.dto.LoginRequest;
import com.dharan.securitylab.dto.RefreshRequest;
import com.dharan.securitylab.dto.TokenResponse;
import com.dharan.securitylab.security.JwtService;
import com.dharan.securitylab.security.RefreshTokenStore;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenStore refreshTokens;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          RefreshTokenStore refreshTokens) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        List<String> roles = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority().substring("ROLE_".length()))
                .toList();
        return issue(authentication.getName(), roles);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        RefreshTokenStore.Session session = refreshTokens.consume(request.refreshToken())
                .orElseThrow(() -> new BadCredentialsException("Refresh token is not valid"));
        return issue(session.username(), session.roles());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        refreshTokens.revoke(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    private TokenResponse issue(String username, List<String> roles) {
        String access = jwtService.createAccessToken(username, roles);
        String refresh = refreshTokens.issue(username, roles, Duration.ofDays(jwtService.refreshDays()));
        return new TokenResponse(access, "Bearer", jwtService.accessSeconds(), refresh);
    }
}
