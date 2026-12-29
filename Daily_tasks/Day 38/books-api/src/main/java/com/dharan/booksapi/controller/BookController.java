package com.dharan.booksapi.controller;

import com.dharan.booksapi.dto.BookPatch;
import com.dharan.booksapi.dto.BookRequest;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.dto.PageResponse;
import com.dharan.booksapi.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping(value = "/api/v1/books",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
@Tag(name = "Books", description = "Create, read, update and delete books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Search books", description = "A page of books, narrowed by any of the filters and sorted by id, title, year or author. Title and author match part of the text, ignoring case. Page size is 1 to 50.")
    @ApiResponse(responseCode = "200", description = "A page of books that match the filters")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "406", description = "Accept is neither JSON nor XML")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public PageResponse<BookResponse> search(
            @Parameter(description = "Part of the title", example = "farm") @RequestParam(name = "title", required = false) String title,
            @Parameter(description = "Part of the author name", example = "orwell") @RequestParam(name = "author", required = false) String author,
            @Parameter(description = "Year of publication", example = "1945") @RequestParam(name = "year", required = false) Integer year,
            @Parameter(description = "Page number, starting at 0", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Books per page", example = "10") @RequestParam(name = "size", defaultValue = "10") int size,
            @Parameter(description = "id, title, year or author", example = "title") @RequestParam(name = "sortBy", defaultValue = "id") String sortBy,
            @Parameter(description = "asc or desc", example = "asc") @RequestParam(name = "dir", defaultValue = "asc") String dir) {
        return service.search(title, author, year, page, size, sortBy, dir);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one book")
    @ApiResponse(responseCode = "200", description = "The book")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public BookResponse get(@Parameter(description = "Book id", example = "1") @PathVariable("id") int id) {
        return service.get(id);
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Create a book", description = "The author is created from the name when it is new.")
    @ApiResponse(responseCode = "201", description = "Book created",
            headers = @Header(name = "Location", description = "URL of the new book",
                    schema = @Schema(type = "string", example = "/api/v1/books/4")))
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "415", ref = "#/components/responses/UnsupportedMediaType")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        BookResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Replace a book", description = "All fields are required and replace the stored values.")
    @ApiResponse(responseCode = "200", description = "The updated book")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "415", ref = "#/components/responses/UnsupportedMediaType")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public BookResponse update(@Parameter(description = "Book id", example = "4") @PathVariable("id") int id,
                               @Valid @RequestBody BookRequest request) {
        return service.update(id, request);
    }

    @PatchMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Change part of a book", description = "Only the fields sent are changed, the rest stay as they are.")
    @ApiResponse(responseCode = "200", description = "The updated book")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "415", ref = "#/components/responses/UnsupportedMediaType")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public BookResponse patch(@Parameter(description = "Book id", example = "4") @PathVariable("id") int id,
                              @Valid @RequestBody BookPatch patch) {
        return service.patch(id, patch);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book")
    @ApiResponse(responseCode = "204", description = "Book deleted, no body")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<Void> delete(@Parameter(description = "Book id", example = "4") @PathVariable("id") int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
