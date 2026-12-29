package com.dharan.booksapi.controller;

import com.dharan.booksapi.dto.LoanRequest;
import com.dharan.booksapi.dto.LoanResponse;
import com.dharan.booksapi.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping(value = "/api/v1",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
@Tag(name = "Loans", description = "Borrow and return books")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping(value = "/members/{memberId}/loans",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @PreAuthorize("hasRole('ADMIN') or @loanAccess.ownsMember(#memberId)")
    @Operation(summary = "Borrow a book", description = "Takes one copy and records the loan in a single transaction. If the member is over the loan limit, everything is rolled back.")
    @ApiResponse(responseCode = "201", description = "Loan created",
            headers = @Header(name = "Location", description = "URL of the new loan",
                    schema = @Schema(type = "string", example = "/api/v1/loans/1")))
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<LoanResponse> borrow(
            @Parameter(description = "Member id", example = "1") @PathVariable("memberId") int memberId,
            @Valid @RequestBody LoanRequest request) {
        LoanResponse created = service.borrow(memberId, request.bookId());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath().path("/api/v1/loans/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/members/{memberId}/loans")
    @PreAuthorize("hasRole('ADMIN') or @loanAccess.ownsMember(#memberId)")
    @Operation(summary = "List the loans of a member")
    @ApiResponse(responseCode = "200", description = "Loans of the member, oldest first")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public List<LoanResponse> byMember(
            @Parameter(description = "Member id", example = "1") @PathVariable("memberId") int memberId) {
        return service.byMember(memberId);
    }

    @GetMapping("/loans/{id}")
    @PreAuthorize("hasRole('ADMIN') or @loanAccess.ownsLoan(#id)")
    @Operation(summary = "Get one loan")
    @ApiResponse(responseCode = "200", description = "The loan")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public LoanResponse get(@Parameter(description = "Loan id", example = "1") @PathVariable("id") int id) {
        return service.get(id);
    }

    @PostMapping("/loans/{id}/return")
    @PreAuthorize("hasRole('ADMIN') or @loanAccess.ownsLoan(#id)")
    @Operation(summary = "Return a book", description = "Marks the loan as returned and gives the copy back.")
    @ApiResponse(responseCode = "200", description = "The returned loan")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public LoanResponse giveBack(@Parameter(description = "Loan id", example = "1") @PathVariable("id") int id) {
        return service.giveBack(id);
    }
}
