package com.dharan.booksapi;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

import com.dharan.booksapi.security.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityTest {

    private static final String NEW_BOOK = """
            {"title":"Refactoring","author":"Martin Fowler","isbn":"9780134757599","year":2018}
            """;
    private static final String BORROW = "{\"bookId\":1}";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void storedPasswordsAreBcryptHashes() {
        var admin = users.findByUsername("admin").orElseThrow();
        assertThat(admin.getPasswordHash()).startsWith("$2a$");
        assertThat(encoder.matches("Admin@123", admin.getPasswordHash())).isTrue();
        assertThat(encoder.matches("admin", admin.getPasswordHash())).isFalse();
    }

    @Test
    void noCredentialsGivesJson401() throws Exception {
        mvc.perform(get("/api/v1/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.instance").value("/api/v1/books"));
    }

    @Test
    void wrongPasswordGivesJson401() throws Exception {
        mvc.perform(get("/api/v1/books").with(httpBasic("asha", "nope")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void userCanReadButNotWriteBooks() throws Exception {
        mvc.perform(get("/api/v1/books").with(httpBasic("asha", "Asha@123"))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/books").with(httpBasic("asha", "Asha@123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_BOOK))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mvc.perform(delete("/api/v1/books/1").with(httpBasic("asha", "Asha@123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanWriteBooks() throws Exception {
        mvc.perform(post("/api/v1/books").with(httpBasic("admin", "Admin@123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_BOOK))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    void userSeesOnlyOwnLoans() throws Exception {
        mvc.perform(get("/api/v1/members/1/loans").with(httpBasic("asha", "Asha@123")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/members/2/loans").with(httpBasic("asha", "Asha@123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mvc.perform(get("/api/v1/members/2/loans").with(httpBasic("admin", "Admin@123")))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotBorrowForSomeoneElse() throws Exception {
        mvc.perform(post("/api/v1/members/2/loans").with(httpBasic("asha", "Asha@123"))
                        .contentType(MediaType.APPLICATION_JSON).content(BORROW))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/members/1/loans").with(httpBasic("asha", "Asha@123"))
                        .contentType(MediaType.APPLICATION_JSON).content(BORROW))
                .andExpect(status().isCreated());
    }

    @Test
    void loanOwnershipIsEnforcedOnReadAndReturn() throws Exception {
        String location = mvc.perform(post("/api/v1/members/1/loans").with(httpBasic("asha", "Asha@123"))
                        .contentType(MediaType.APPLICATION_JSON).content(BORROW))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        String path = location.substring(location.indexOf("/api/"));

        mvc.perform(get(path).with(httpBasic("ravi", "Ravi@123"))).andExpect(status().isForbidden());
        mvc.perform(post(path + "/return").with(httpBasic("ravi", "Ravi@123"))).andExpect(status().isForbidden());
        mvc.perform(get(path).with(httpBasic("asha", "Asha@123"))).andExpect(status().isOk());
        mvc.perform(post(path + "/return").with(httpBasic("asha", "Asha@123"))).andExpect(status().isOk());
    }

    @Test
    void swaggerDocsStayPublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void unknownPathsAreDenied() throws Exception {
        mvc.perform(get("/api/v1/secret").with(httpBasic("admin", "Admin@123")))
                .andExpect(status().isForbidden());
    }
}
