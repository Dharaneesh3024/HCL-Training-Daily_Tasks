package com.dharan.rentalservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rentalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Rental Service API")
                        .version("v1")
                        .description("Vehicle catalogue, rental quotes, maintenance blocks and bookings for the car rental project. "
                                + "Errors are returned as problem details (application/problem+json)."))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))
                        .addSchemas("Problem", problemSchema())
                        .addSchemas("FieldProblem", fieldProblemSchema())
                        .addResponses("ValidationFailed", problem("Validation failed or the body could not be read",
                                examples(
                                        example("Invalid field", validation("/api/v1/vehicles", "plate",
                                                "must look like TN01AB1234")),
                                        example("Malformed body", body(400, "Bad Request", "Failed to read request",
                                                "/api/v1/vehicles")))))
                        .addResponses("BadRequest", problem("A path or query value is missing, has the wrong type or breaks a limit",
                                examples(
                                        example("Wrong type", body(400, "Bad Request",
                                                "Failed to convert 'id' with value: 'abc'", "/api/v1/vehicles/abc")),
                                        example("Booking too long", body(400, "Bad Request",
                                                "Choose 1 to 7 days or contact dev-support@localhost",
                                                "/api/v1/vehicles/1/quote")))))
                        .addResponses("Unauthorized", problem("Missing, invalid or expired access token",
                                examples(example("No token", body(401, "Unauthorized",
                                        "A valid access token is required to access this resource",
                                        "/api/v1/vehicles")))))
                        .addResponses("Forbidden", problem("The role is not allowed to do this",
                                examples(
                                        example("Wrong role", body(403, "Forbidden",
                                                "You do not have permission to perform this action",
                                                "/api/v1/vehicles")),
                                        example("Other customer", body(403, "Forbidden",
                                                "You do not have permission to perform this action",
                                                "/api/v1/vehicles/1/bookings")))))
                        .addResponses("NotFound", problem("Resource not found",
                                examples(example("Missing vehicle", body(404, "Not Found", "No vehicle with id 99",
                                        "/api/v1/vehicles/99")))))
                        .addResponses("Conflict", problem("The request conflicts with existing data",
                                examples(
                                        example("Duplicate plate", body(409, "Conflict",
                                                "Plate TN01AA1000 already exists", "/api/v1/vehicles")),
                                        example("Overlapping block", body(409, "Conflict",
                                                "Dates overlap an existing maintenance block",
                                                "/api/v1/vehicles/1/maintenance-blocks")),
                                        example("Already booked", body(409, "Conflict",
                                                "Vehicle is already booked on those dates",
                                                "/api/v1/vehicles/1/bookings")),
                                        example("Concurrent booking", body(409, "Conflict",
                                                "The vehicle was changed by another request, please retry",
                                                "/api/v1/vehicles/1/bookings")))))
                        .addResponses("Unprocessable", problem("The data is valid but breaks a business rule",
                                examples(
                                example("Unknown branch", body(422, "Unprocessable Entity",
                                        "No branch named Nowhere", "/api/v1/vehicles")),
                                example("End not after start", body(422, "Unprocessable Entity",
                                        "End date must be after start date", "/api/v1/vehicles/1/maintenance-blocks")))))
                        .addResponses("InternalError", problem("Unexpected server error",
                                examples(example("Unexpected", body(500, "Internal server error",
                                        "Something went wrong on the server", "/api/v1/vehicles"))))));
    }

    private Schema<?> problemSchema() {
        return new ObjectSchema()
                .addProperty("type", new StringSchema().example("about:blank"))
                .addProperty("title", new StringSchema().example("Validation failed"))
                .addProperty("status", new IntegerSchema().example(400))
                .addProperty("detail", new StringSchema().example("Request has 1 invalid field(s)"))
                .addProperty("instance", new StringSchema().example("/api/v1/vehicles"))
                .addProperty("errors", new ArraySchema().items(new Schema<Object>().$ref("#/components/schemas/FieldProblem")));
    }

    private Schema<?> fieldProblemSchema() {
        return new ObjectSchema()
                .addProperty("field", new StringSchema().example("plate"))
                .addProperty("message", new StringSchema().example("must look like TN01AB1234"));
    }

    private ApiResponse problem(String description, Map<String, Example> examples) {
        MediaType media = new MediaType().schema(new Schema<Object>().$ref("#/components/schemas/Problem"));
        media.setExamples(examples);
        return new ApiResponse().description(description)
                .content(new Content().addMediaType("application/problem+json", media));
    }

    private Map<String, Example> examples(Object[]... named) {
        Map<String, Example> result = new LinkedHashMap<>();
        for (Object[] pair : named) {
            result.put((String) pair[0], (Example) pair[1]);
        }
        return result;
    }

    private Object[] example(String name, Object value) {
        Example example = new Example();
        example.setValue(value);
        return new Object[] {name, example};
    }

    private Map<String, Object> body(int status, String title, String detail, String instance) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", "about:blank");
        map.put("title", title);
        map.put("status", status);
        map.put("detail", detail);
        map.put("instance", instance);
        return map;
    }

    private Map<String, Object> validation(String instance, String field, String message) {
        Map<String, Object> map = body(400, "Validation failed", "Request has 1 invalid field(s)", instance);
        map.put("errors", List.of(Map.of("field", field, "message", message)));
        return map;
    }
}
