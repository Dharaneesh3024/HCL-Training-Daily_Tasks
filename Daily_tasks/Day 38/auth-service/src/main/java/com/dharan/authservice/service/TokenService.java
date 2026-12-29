package com.dharan.authservice.service;

import com.dharan.authservice.dto.TokenResponse;
import com.dharan.authservice.model.AppUser;
import com.dharan.authservice.model.RefreshToken;
import com.dharan.authservice.model.RevokedToken;
import com.dharan.authservice.model.Role;
import com.dharan.authservice.repository.RefreshTokenRepository;
import com.dharan.authservice.repository.RevokedTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final RefreshTokenRepository refreshTokens;
    private final RevokedTokenRepository revokedTokens;
    private final Duration accessLifetime;
    private final Duration refreshLifetime;

    public TokenService(
            JwtEncoder encoder,
            JwtDecoder decoder,
            RefreshTokenRepository refreshTokens,
            RevokedTokenRepository revokedTokens,
            @Value("${jwt.expiry-minutes}") long expiryMinutes,
            @Value("${jwt.refresh-expiry-days}") long refreshExpiryDays) {
        this.encoder = encoder;
        this.decoder = decoder;
        this.refreshTokens = refreshTokens;
        this.revokedTokens = revokedTokens;
        this.accessLifetime = Duration.ofMinutes(expiryMinutes);
        this.refreshLifetime = Duration.ofDays(refreshExpiryDays);
    }

    @Transactional
    public TokenResponse issue(AppUser user) {
        Instant now = Instant.now();
        String accessToken = encodeAccessToken(user, now);
        Instant refreshExpiry = now.plus(refreshLifetime);
        String refreshToken = encodeRefreshToken(user, now, refreshExpiry);
        refreshTokens.save(new RefreshToken(hash(refreshToken), user, refreshExpiry));
        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                accessLifetime.toSeconds(),
                refreshLifetime.toSeconds());
    }

    @Transactional
    public TokenResponse refresh(String rawRefreshToken) {
        Jwt jwt = decode(rawRefreshToken);
        if (!"refresh".equals(jwt.getClaimAsString("token_type"))) {
            throw new BadCredentialsException("Invalid token type");
        }
        RefreshToken stored = refreshTokens.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new BadCredentialsException("Refresh token not recognized"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token is expired or revoked");
        }
        stored.revoke();
        return issue(stored.getUser());
    }

    @Transactional
    public void revoke(String accessToken, String rawRefreshToken) {
        if (accessToken != null && !accessToken.isBlank()) {
            try {
                Jwt jwt = decoder.decode(accessToken);
                String jti = jwt.getId();
                Instant expiresAt = jwt.getExpiresAt();
                if (jti != null && expiresAt != null && !revokedTokens.existsById(jti)) {
                    revokedTokens.save(new RevokedToken(jti, expiresAt));
                }
            } catch (JwtException ignored) {
            }
        }
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokens.findByTokenHash(hash(rawRefreshToken)).ifPresent(RefreshToken::revoke);
        }
    }

    private String encodeAccessToken(AppUser user, Instant now) {
        List<String> roles = user.getRoles().stream().map(Role::name).sorted().toList();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("auth-service")
                .subject(user.getUsername())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiresAt(now.plus(accessLifetime))
                .claim("token_type", "access")
                .claim("roles", roles);
        if (user.getCustomerId() != null) {
            claims.claim("customerId", user.getCustomerId());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }

    private String encodeRefreshToken(AppUser user, Instant now, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("auth-service")
                .subject(user.getUsername())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("token_type", "refresh")
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private Jwt decode(String token) {
        try {
            return decoder.decode(token);
        } catch (JwtException ex) {
            throw new BadCredentialsException("Invalid or expired token", ex);
        }
    }

    private static String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }
}
