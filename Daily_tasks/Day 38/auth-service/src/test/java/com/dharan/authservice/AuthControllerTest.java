package com.dharan.authservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dharan.authservice.repository.AppUserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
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

    private JsonNode loginNode(String username, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body);
    }

    private String login(String username, String password) throws Exception {
        return loginNode(username, password).get("accessToken").asText();
    }

    @Test
    void passwordsAreStoredAsBcrypt() {
        var arun = users.findByUsername("arun").orElseThrow();
        assertThat(arun.getPasswordHash()).startsWith("$2a$");
        assertThat(passwordEncoder.matches("Arun@123", arun.getPasswordHash())).isTrue();
    }

    @Test
    void loginReturnsShortLivedAccessAndRefreshTokens() throws Exception {
        JsonNode response = loginNode("arun", "Arun@123");
        assertThat(response.get("tokenType").asText()).isEqualTo("Bearer");
        assertThat(response.get("expiresIn").asLong()).isEqualTo(300);
        assertThat(response.get("refreshExpiresIn").asLong()).isEqualTo(604800);

        Jwt access = decoder.decode(response.get("accessToken").asText());
        assertThat(access.getSubject()).isEqualTo("arun");
        assertThat(access.getId()).isNotBlank();
        assertThat(access.getClaimAsString("token_type")).isEqualTo("access");
        assertThat(access.getClaimAsStringList("roles")).containsExactly("CUSTOMER");
        assertThat(access.<Number>getClaim("customerId").intValue()).isEqualTo(1);
        assertThat(access.getExpiresAt()).isAfter(Instant.now());

        Jwt refresh = decoder.decode(response.get("refreshToken").asText());
        assertThat(refresh.getSubject()).isEqualTo("arun");
        assertThat(refresh.getClaimAsString("token_type")).isEqualTo("refresh");
        assertThat(refresh.getExpiresAt()).isAfter(access.getExpiresAt());
    }

    @Test
    void refreshIssuesNewTokensAndRotatesOldRefreshToken() throws Exception {
        JsonNode initial = loginNode("arun", "Arun@123");
        String firstAccess = initial.get("accessToken").asText();
        String firstRefresh = initial.get("refreshToken").asText();

        String refreshedBody = mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + firstRefresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(300))
                .andReturn().getResponse().getContentAsString();

        JsonNode refreshed = json.readTree(refreshedBody);
        String secondAccess = refreshed.get("accessToken").asText();
        String secondRefresh = refreshed.get("refreshToken").asText();

        assertThat(secondAccess).isNotEqualTo(firstAccess);
        assertThat(secondRefresh).isNotEqualTo(firstRefresh);

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + secondAccess))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("arun"));

        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + firstRefresh + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void refreshRejectsAccessTokenAndGarbage() throws Exception {
        String accessToken = login("arun", "Arun@123");

        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + accessToken + "\"}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"not.a.token\"}"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void logoutRevokesAccessAndRefreshTokens() throws Exception {
        JsonNode session = loginNode("divya", "Divya@123");
        String accessToken = session.get("accessToken").asText();
        String refreshToken = session.get("refreshToken").asText();

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));

        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tamperedTokenIsRejected() throws Exception {
        String token = login("arun", "Arun@123");
        String[] parts = token.split("\\.");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"admin\",\"roles\":[\"ADMIN\"],\"token_type\":\"access\"}".getBytes());
        String tampered = parts[0] + "." + forgedPayload + "." + parts[2];

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void refreshTokenCannotBeUsedAsAccessToken() throws Exception {
        String refreshToken = loginNode("arun", "Arun@123").get("refreshToken").asText();
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + refreshToken))
                .andExpect(status().isUnauthorized());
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
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("admin")
                .id(UUID.randomUUID().toString())
                .issuedAt(past.minusSeconds(60))
                .expiresAt(past)
                .claim("token_type", "access")
                .claim("roles", List.of("ADMIN"))
                .build();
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
