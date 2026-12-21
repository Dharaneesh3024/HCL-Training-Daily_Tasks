package com.dharan.securitylab;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityFlowTest {

    @Autowired
    private MockMvc mvc;

    @Value("${jwt.secret}")
    private String secret;

    private String loginJson(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    private String body(String username, String password, String field) throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$." + field);
    }

    private String adminToken() throws Exception {
        return body("admin", "Admin@123", "accessToken");
    }

    private String studentToken() throws Exception {
        return body("student", "Student@123", "accessToken");
    }

    @Test
    void publicEndpointNeedsNoToken() throws Exception {
        mvc.perform(get("/api/public/info")).andExpect(status().isOk());
    }

    @Test
    void protectedEndpointsRejectMissingToken() throws Exception {
        mvc.perform(get("/api/profile")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/student/marks")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("admin", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithBlankFieldsReturns400() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsBothTokens() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("admin", "Admin@123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresInSeconds").value(900));
    }

    @Test
    void profileShowsUserAndRole() throws Exception {
        mvc.perform(get("/api/profile").header("Authorization", "Bearer " + studentToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("student"))
                .andExpect(jsonPath("$.roles[0]").value("STUDENT"));
    }

    @Test
    void adminCanReachAdminEndpoint() throws Exception {
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + adminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void studentIsForbiddenFromAdminEndpoint() throws Exception {
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + studentToken()))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCanReachStudentEndpoint() throws Exception {
        mvc.perform(get("/api/student/marks").header("Authorization", "Bearer " + studentToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void adminIsForbiddenFromStudentEndpoint() throws Exception {
        mvc.perform(get("/api/student/marks").header("Authorization", "Bearer " + adminToken()))
                .andExpect(status().isForbidden());
    }

    @Test
    void tokenWithForgedPayloadIsRejected() throws Exception {
        String[] parts = studentToken().split("\\.");
        String forged = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"iss\":\"security-lab\",\"sub\":\"student\",\"roles\":[\"ADMIN\"],\"exp\":9999999999}"
                        .getBytes(StandardCharsets.UTF_8));
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + parts[0] + "." + forged + "." + parts[2]))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        String token = Jwts.builder().issuer("security-lab").subject("admin").claim("roles", List.of("ADMIN"))
                .issuedAt(new Date()).expiration(Date.from(Instant.now().plusSeconds(600)))
                .signWith(Keys.hmacShaKeyFor("another-test-only-secret-0123456789abcdef".getBytes(StandardCharsets.UTF_8)),
                        Jwts.SIG.HS256)
                .compact();
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejectedWithExpiredMessage() throws Exception {
        Instant now = Instant.now();
        String token = Jwts.builder().issuer("security-lab").subject("admin").claim("roles", List.of("ADMIN"))
                .issuedAt(Date.from(now.minusSeconds(600))).expiration(Date.from(now.minusSeconds(300)))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Access token expired"));
    }

    @Test
    void refreshTokenWorksOnceThenIsRevoked() throws Exception {
        String refresh = body("student", "Student@123", "refreshToken");
        String json = "{\"refreshToken\":\"" + refresh + "\"}";
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        String refresh = body("admin", "Admin@123", "refreshToken");
        String json = "{\"refreshToken\":\"" + refresh + "\"}";
        mvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
    }
}
