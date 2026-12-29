package com.dharan.rentalservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"dev", "test"})
class JwtTokenTest {

    private static final String OTHER_SECRET = "a-completely-different-secret-key-99";

    @Autowired
    private MockMvc mvc;

    @Value("${jwt.secret}")
    private String secret;

    private String token(String key, Instant expires, List<String> roles) throws JOSEException {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("arun")
                .issueTime(Date.from(Instant.now().minusSeconds(120)))
                .expirationTime(Date.from(expires))
                .claim("roles", roles)
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(key.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }

    @Test
    void validSignedTokenIsAccepted() throws Exception {
        String token = token(secret, Instant.now().plusSeconds(600), List.of("CUSTOMER"));
        mvc.perform(get("/api/v1/branches").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() throws Exception {
        String token = token(OTHER_SECRET, Instant.now().plusSeconds(600), List.of("ADMIN"));
        mvc.perform(get("/api/v1/branches").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        String token = token(secret, Instant.now().minusSeconds(60), List.of("ADMIN"));
        mvc.perform(get("/api/v1/branches").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWithoutKnownRoleIsForbidden() throws Exception {
        String token = token(secret, Instant.now().plusSeconds(600), List.of("GUEST"));
        mvc.perform(get("/api/v1/branches").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
