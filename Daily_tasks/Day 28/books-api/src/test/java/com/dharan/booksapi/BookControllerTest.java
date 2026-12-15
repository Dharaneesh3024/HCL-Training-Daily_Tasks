package com.dharan.booksapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void searchByAuthorFiltersList() throws Exception {
        mvc.perform(get("/api/v1/books").param("author", "orwell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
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
    void blankTitleReturns400() throws Exception {
        String body = "{\"title\":\"\",\"author\":\"Someone\",\"isbn\":\"1\",\"year\":2010}";
        mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturns204ThenGetReturns404() throws Exception {
        mvc.perform(delete("/api/v1/books/2")).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/books/2")).andExpect(status().isNotFound());
    }
}
