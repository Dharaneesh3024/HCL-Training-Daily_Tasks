package com.dharan.booksapi.config;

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
    public OpenAPI booksOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Books API")
                        .version("v1")
                        .description("Books, authors and loans, stored in MySQL. JSON by default, XML with Accept: application/xml. "
                                + "Errors are returned as problem details (application/problem+json)."))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("basic"))
                        .addSchemas("Problem", problemSchema())
                        .addSchemas("FieldProblem", fieldProblemSchema())
                        .addResponses("ValidationFailed", problem("Validation failed or the body could not be read",
                                examples(
                                        example("Invalid field", validation("/api/v1/books", "isbn",
                                                "must be a valid ISBN-10 or ISBN-13")),
                                        example("Malformed body", body(400, "Bad Request", "Failed to read request",
                                                "/api/v1/books")))))
                        .addResponses("BadRequest", problem("A path or query value has the wrong type",
                                examples(example("Wrong type", body(400, "Bad Request",
                                        "Failed to convert 'id' with value: 'abc'", "/api/v1/books/abc")))))
                        .addResponses("Unauthorized", problem("Missing or wrong credentials",
                                examples(example("No credentials", body(401, "Unauthorized",
                                        "Valid credentials are required to access this resource", "/api/v1/books")))))
                        .addResponses("Forbidden", problem("The role is not allowed to do this",
                                examples(example("Wrong role", body(403, "Forbidden",
                                        "You do not have permission to perform this action", "/api/v1/books")))))
                        .addResponses("NotFound", problem("Resource not found",
                                examples(example("Missing book", body(404, "Not Found", "No book with id 999",
                                        "/api/v1/books/999")))))
                        .addResponses("Conflict", problem("The request conflicts with existing data",
                                examples(
                                        example("Duplicate ISBN", body(409, "Conflict",
                                                "ISBN 9780132350884 already exists", "/api/v1/books")),
                                        example("Loan limit", body(409, "Conflict",
                                                "Member 1 already has 2 books on loan", "/api/v1/members/1/loans")),
                                        example("No copies", body(409, "Conflict",
                                                "No copies of book 3 are available", "/api/v1/members/1/loans")))))
                        .addResponses("UnsupportedMediaType", problem("Content-Type is not JSON or XML",
                                examples(example("Plain text body", body(415, "Unsupported Media Type",
                                        "Content-Type 'text/plain' is not supported.", "/api/v1/books")))))
                        .addResponses("InternalError", problem("Unexpected server error",
                                examples(example("Unexpected", body(500, "Internal server error",
                                        "Something went wrong on the server", "/api/v1/books"))))));
    }

    private Schema<?> problemSchema() {
        return new ObjectSchema()
                .addProperty("type", new StringSchema().example("about:blank"))
                .addProperty("title", new StringSchema().example("Validation failed"))
                .addProperty("status", new IntegerSchema().example(400))
                .addProperty("detail", new StringSchema().example("Request has 1 invalid field(s)"))
                .addProperty("instance", new StringSchema().example("/api/v1/books"))
                .addProperty("errors", new ArraySchema().items(new Schema<Object>().$ref("#/components/schemas/FieldProblem")));
    }

    private Schema<?> fieldProblemSchema() {
        return new ObjectSchema()
                .addProperty("field", new StringSchema().example("isbn"))
                .addProperty("message", new StringSchema().example("must be a valid ISBN-10 or ISBN-13"));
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
