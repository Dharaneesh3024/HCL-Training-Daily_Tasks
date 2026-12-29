package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.dto.MaintenanceBlockRequest;
import com.dharan.rentalservice.dto.MaintenanceBlockResponse;
import com.dharan.rentalservice.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/vehicles/{vehicleId}/maintenance-blocks")
@Tag(name = "Maintenance blocks", description = "Dates when a vehicle is taken out of service")
public class MaintenanceController {

    private final MaintenanceService service;

    public MaintenanceController(MaintenanceService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List maintenance blocks of a vehicle")
    @ApiResponse(responseCode = "200", description = "Blocks sorted by start date")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public List<MaintenanceBlockResponse> list(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable("vehicleId") int vehicleId) {
        return service.list(vehicleId);
    }

    @PostMapping
    @Operation(summary = "Block a vehicle for maintenance")
    @ApiResponse(responseCode = "201", description = "Block created",
            headers = @Header(name = "Location", description = "URL of the new block",
                    schema = @Schema(type = "string", example = "/api/v1/vehicles/1/maintenance-blocks/1")))
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "422", ref = "#/components/responses/Unprocessable")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<MaintenanceBlockResponse> create(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable("vehicleId") int vehicleId,
            @Valid @RequestBody MaintenanceBlockRequest request) {
        MaintenanceBlockResponse created = service.create(vehicleId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{blockId}")
    @Operation(summary = "Remove a maintenance block")
    @ApiResponse(responseCode = "204", description = "Block removed, no body")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable("vehicleId") int vehicleId,
            @Parameter(description = "Block id", example = "1") @PathVariable("blockId") int blockId) {
        service.delete(vehicleId, blockId);
        return ResponseEntity.noContent().build();
    }
}
