package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.dto.BranchResponse;
import com.dharan.rentalservice.service.BranchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/branches")
@Tag(name = "Branches")
public class BranchController {

    private final BranchService service;

    public BranchController(BranchService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List branches", description = "Every branch with the number of vehicles it owns, loaded with one query.")
    @ApiResponse(responseCode = "200", description = "All branches")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public List<BranchResponse> list() {
        return service.list();
    }
}
