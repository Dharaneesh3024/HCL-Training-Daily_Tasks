package com.dharan.authservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.dharan.authservice.repository.AppUserRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private JwtDecoder decoder;

    @Autowired
    private JwtEncoder encoder;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String login(String username, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("accessToken").asText();
    }

    @Test
    void passwordsAreStoredAsBcrypt() {
        var arun = users.findByUsername("arun").orElseThrow();
        assertThat(arun.getPasswordHash()).startsWith("$2a$");
        assertThat(passwordEncoder.matches("Arun@123", arun.getPasswordHash())).isTrue();
    }

    @Test
    void loginReturnsSignedTokenWithRolesAndCustomerId() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"arun\",\"password\":\"Arun@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600));

        Jwt jwt = decoder.decode(login("arun", "Arun@123"));
        assertThat(jwt.getSubject()).isEqualTo("arun");
        assertThat(jwt.getClaimAsStringList("roles")).containsExactly("CUSTOMER");
        assertThat(jwt.<Number>getClaim("customerId").intValue()).isEqualTo(1);
        assertThat(jwt.getExpiresAt()).isAfter(Instant.now());
    }

    @Test
    void staffTokenHasNoCustomerId() throws Exception {
        Jwt jwt = decoder.decode(login("staff", "Staff@123"));
        assertThat(jwt.getClaimAsStringList("roles")).containsExactly("STAFF");
        assertThat(jwt.hasClaim("customerId")).isFalse();
    }

    @Test
    void wrongPasswordGivesJson401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"arun\",\"password\":\"nope\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void unknownUserGivesJson401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ghost\",\"password\":\"Ghost@123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void blankLoginIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void meNeedsAToken() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + login("divya", "Divya@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("divya"))
                .andExpect(jsonPath("$.customerId").value(2))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void garbageTokenIsRejected() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        Instant past = Instant.now().minusSeconds(3600);
        JwtClaimsSet claims = JwtClaimsSet.builder().subject("admin").issuedAt(past.minusSeconds(60))
                .expiresAt(past).claim("roles", java.util.List.of("ADMIN")).build();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAdminManagesUsers() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + login("staff", "Staff@123")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + login("arun", "Arun@123")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + login("admin", "Admin@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void adminCreatesAUserWhoCanLogIn() throws Exception {
        String admin = login("admin", "Admin@123");
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"meera\",\"password\":\"Meera@1234\",\"roles\":[\"CUSTOMER\"],\"customerId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("meera"))
                .andExpect(jsonPath("$.roles[0]").value("CUSTOMER"));
        login("meera", "Meera@1234");
    }

    @Test
    void duplicateUsernameIs409AndShortPasswordIs400() throws Exception {
        String admin = login("admin", "Admin@123");
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"arun\",\"password\":\"Another@123\",\"roles\":[\"CUSTOMER\"]}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newuser\",\"password\":\"short\",\"roles\":[\"STAFF\"]}"))
                .andExpect(status().isBadRequest());
    }
}
