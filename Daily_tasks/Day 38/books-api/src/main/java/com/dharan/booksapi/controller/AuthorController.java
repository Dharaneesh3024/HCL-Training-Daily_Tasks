package com.dharan.booksapi.controller;

import com.dharan.booksapi.dto.AuthorResponse;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.service.AuthorService;
import com.dharan.booksapi.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/authors",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
@Tag(name = "Authors", description = "Authors and the books written by them")
public class AuthorController {

    private final AuthorService authors;
    private final BookService books;

    public AuthorController(AuthorService authors, BookService books) {
        this.authors = authors;
        this.books = books;
    }

    @GetMapping
    @Operation(summary = "List authors")
    @ApiResponse(responseCode = "200", description = "All authors")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public List<AuthorResponse> list() {
        return authors.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one author")
    @ApiResponse(responseCode = "200", description = "The author")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public AuthorResponse get(@Parameter(description = "Author id", example = "1") @PathVariable("id") int id) {
        return authors.get(id);
    }

    @GetMapping("/{id}/books")
    @Operation(summary = "List the books of an author")
    @ApiResponse(responseCode = "200", description = "Books written by the author")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public List<BookResponse> booksOf(@Parameter(description = "Author id", example = "1") @PathVariable("id") int id) {
        return books.byAuthor(id);
    }
}
