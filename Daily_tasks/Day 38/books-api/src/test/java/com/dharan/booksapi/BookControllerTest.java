package com.dharan.booksapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(roles = "ADMIN")
class BookControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void searchByAuthorFiltersList() throws Exception {
        mvc.perform(get("/api/v1/books").param("author", "orwell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void pageIsSortedAndSized() throws Exception {
        mvc.perform(get("/api/v1/books").param("page", "0").param("size", "2").param("sortBy", "title").param("dir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Nineteen Eighty-Four"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void sortingByAnUnknownFieldReturns400() throws Exception {
        mvc.perform(get("/api/v1/books").param("sortBy", "password")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/books").param("size", "500")).andExpect(status().isBadRequest());
    }

    @Test
    void authorsListShowsBookCounts() throws Exception {
        mvc.perform(get("/api/v1/authors"))
                .andExpect(jsonPath("$[0].name").value("George Orwell"))
                .andExpect(jsonPath("$[0].bookCount").value(2));
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        String body = "{\"title\":\"Refactoring\",\"author\":\"Martin Fowler\",\"isbn\":\"9780134757599\",\"year\":2018}";
        mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    void duplicateIsbnReturns409() throws Exception {
        String body = "{\"title\":\"Copy\",\"author\":\"Someone\",\"isbn\":\"9780132350884\",\"year\":2010}";
        mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void blankTitleReturns400ProblemDetail() throws Exception {
        String body = "{\"title\":\"\",\"author\":\"Someone\",\"isbn\":\"9780134757599\",\"year\":2010}";
        mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @Test
    void invalidIsbnReturns400() throws Exception {
        String body = "{\"title\":\"X\",\"author\":\"Y\",\"isbn\":\"9780451524936\",\"year\":2010}";
        mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("isbn"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content("{ not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void nonNumericIdReturns400() throws Exception {
        mvc.perform(get("/api/v1/books/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturns204ThenGetReturns404() throws Exception {
        mvc.perform(delete("/api/v1/books/2")).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/books/2")).andExpect(status().isNotFound());
    }

    @Test
    void acceptXmlReturnsXml() throws Exception {
        mvc.perform(get("/api/v1/books/2").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
    }

    @Test
    void unsupportedAcceptReturns406() throws Exception {
        mvc.perform(get("/api/v1/books").accept(MediaType.TEXT_PLAIN)).andExpect(status().isNotAcceptable());
    }

    @Test
    void patchChangesOnlySentFields() throws Exception {
        mvc.perform(patch("/api/v1/books/1").contentType(MediaType.APPLICATION_JSON).content("{\"year\":1950}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value(1950))
                .andExpect(jsonPath("$.title").value("Nineteen Eighty-Four"));
    }

    @Test
    void booksOfAuthorAreNested() throws Exception {
        mvc.perform(get("/api/v1/authors/1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
