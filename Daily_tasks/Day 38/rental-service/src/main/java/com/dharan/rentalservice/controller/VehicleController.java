package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.config.RentalProperties;
import com.dharan.rentalservice.dto.PageResponse;
import com.dharan.rentalservice.dto.VehiclePatch;
import com.dharan.rentalservice.dto.VehicleRequest;
import com.dharan.rentalservice.dto.VehicleResponse;
import com.dharan.rentalservice.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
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
@RequestMapping("/api/v1")
public class VehicleController {

    private final VehicleService service;
    private final RentalProperties properties;
    private final Environment environment;

    public VehicleController(VehicleService service, RentalProperties properties, Environment environment) {
        this.service = service;
        this.properties = properties;
        this.environment = environment;
    }

    @GetMapping("/vehicles")
    @Tag(name = "Vehicles")
    @Operation(summary = "List vehicles", description = "A page of active vehicles, narrowed by category and branch (ignoring case) and sorted by id, model, category, dailyRate or branch. Page size is 1 to 50.")
    @ApiResponse(responseCode = "200", description = "A page of vehicles that match the filters")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public PageResponse<VehicleResponse> list(
            @Parameter(description = "Vehicle category", example = "SUV") @RequestParam(name = "category", required = false) String category,
            @Parameter(description = "Branch name", example = "Chennai Central") @RequestParam(name = "branch", required = false) String branch,
            @Parameter(description = "Page number, starting at 0", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Vehicles per page", example = "10") @RequestParam(name = "size", defaultValue = "10") int size,
            @Parameter(description = "id, model, category, dailyRate or branch", example = "dailyRate") @RequestParam(name = "sortBy", defaultValue = "id") String sortBy,
            @Parameter(description = "asc or desc", example = "asc") @RequestParam(name = "dir", defaultValue = "asc") String dir) {
        return service.list(category, branch, page, size, sortBy, dir);
    }

    @GetMapping("/vehicles/{id}")
    @Tag(name = "Vehicles")
    @Operation(summary = "Get one vehicle", description = "Also returns inactive vehicles.")
    @ApiResponse(responseCode = "200", description = "The vehicle")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public VehicleResponse get(@Parameter(description = "Vehicle id", example = "1") @PathVariable("id") int id) {
        return service.get(id);
    }

    @PostMapping("/vehicles")
    @Tag(name = "Vehicles")
    @Operation(summary = "Create a vehicle")
    @ApiResponse(responseCode = "201", description = "Vehicle created",
            headers = @Header(name = "Location", description = "URL of the new vehicle",
                    schema = @Schema(type = "string", example = "/api/v1/vehicles/6")))
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "422", ref = "#/components/responses/Unprocessable")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody VehicleRequest request) {
        VehicleResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/vehicles/{id}")
    @Tag(name = "Vehicles")
    @Operation(summary = "Replace a vehicle", description = "All fields are required and replace the stored values.")
    @ApiResponse(responseCode = "200", description = "The updated vehicle")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "422", ref = "#/components/responses/Unprocessable")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public VehicleResponse update(@Parameter(description = "Vehicle id", example = "6") @PathVariable("id") int id,
                                  @Valid @RequestBody VehicleRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/vehicles/{id}")
    @Tag(name = "Vehicles")
    @Operation(summary = "Change part of a vehicle", description = "Only the fields sent are changed, the rest stay as they are.")
    @ApiResponse(responseCode = "200", description = "The updated vehicle")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "422", ref = "#/components/responses/Unprocessable")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public VehicleResponse patch(@Parameter(description = "Vehicle id", example = "6") @PathVariable("id") int id,
                                 @Valid @RequestBody VehiclePatch patch) {
        return service.patch(id, patch);
    }

    @DeleteMapping("/vehicles/{id}")
    @Tag(name = "Vehicles")
    @Operation(summary = "Delete a vehicle")
    @ApiResponse(responseCode = "204", description = "Vehicle deleted, no body")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<Void> delete(@Parameter(description = "Vehicle id", example = "6") @PathVariable("id") int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/vehicles/{id}/quote")
    @Tag(name = "Vehicles")
    @Operation(summary = "Quote a rental", description = "Rental amount for the number of days, limited by the max booking days of the active profile.")
    @ApiResponse(responseCode = "200", description = "The quote")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public VehicleService.Quote quote(@Parameter(description = "Vehicle id", example = "1") @PathVariable("id") int id,
                                      @Parameter(description = "Number of days", example = "3") @RequestParam("days") int days) {
        return service.quote(id, days);
    }

    @GetMapping("/settings")
    @Tag(name = "Settings")
    @Operation(summary = "Show active settings", description = "Active profiles and the rental settings bound from the profile file.")
    @ApiResponse(responseCode = "200", description = "Profiles and settings",
            content = @Content(mediaType = "application/json", examples = @ExampleObject(name = "dev",
                    value = "{\"activeProfiles\":[\"dev\"],\"rental\":{\"maxBookingDays\":7,\"lateFeeFactor\":1.0,\"supportEmail\":\"dev-support@localhost\"}}")))
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public Map<String, Object> settings() {
        return Map.of("activeProfiles", Arrays.asList(environment.getActiveProfiles()), "rental", properties);
    }
}
