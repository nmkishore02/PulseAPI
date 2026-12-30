package com.pulseapi.config;

import com.pulseapi.dto.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Describes the API as a whole for Swagger UI, and defines each error
 * response once so the controllers can refer to it by name instead of
 * repeating it on every endpoint.
 */
@Configuration
public class OpenApiConfig {

    /** Names used by the controllers: {@code @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)}. */
    public static final String VALIDATION_ERROR = "#/components/responses/ValidationError";
    public static final String BAD_REQUEST = "#/components/responses/BadRequest";
    public static final String NOT_FOUND = "#/components/responses/NotFound";
    public static final String DUPLICATE = "#/components/responses/Duplicate";
    public static final String IN_USE = "#/components/responses/InUse";

    private static final String TIMESTAMP = "2026-12-30T10:15:30.123Z";

    @Bean
    public OpenAPI pulseApi() {
        Components components = new Components();
        // Register the ErrorResponse schema (and its nested FieldError) so the responses below can point at it.
        ModelConverters.getInstance().readAll(ErrorResponse.class).forEach(components::addSchemas);

        components.addResponses("ValidationError", error(
                "One or more fields broke a validation rule. `fieldErrors` lists each of them.",
                body(400, "Bad Request", "Validation failed", "/api/v1/categories",
                        List.of(Map.of("field", "name", "message", "name is required")))));
        components.addResponses("BadRequest", error(
                "The request could not be read: malformed JSON, a missing body, or a parameter of the wrong type.",
                body(400, "Bad Request", "Parameter 'id' has an invalid value: 'abc'", "/api/v1/categories/abc",
                        List.of())));
        components.addResponses("NotFound", error(
                "No record exists with the id in the URL.",
                body(404, "Not Found", "Category with id 9999 was not found", "/api/v1/categories/9999",
                        List.of())));
        components.addResponses("Duplicate", error(
                "A value that must be unique is already used by another record.",
                body(409, "Conflict", "Category with name 'Books' already exists", "/api/v1/categories",
                        List.of())));
        components.addResponses("InUse", error(
                "The record is still referenced by others and cannot be deleted.",
                body(409, "Conflict", "Category with id 1 still has products and cannot be deleted",
                        "/api/v1/categories/1", List.of())));

        return new OpenAPI()
                .info(new Info()
                        .title("PulseAPI")
                        .version("1.0.0")
                        .description("""
                                Product inventory REST API built with Spring Boot and MySQL.

                                **Resources:** categories and products (each product belongs to one category).

                                **Errors:** every error uses the same JSON body with `timestamp`, `status`, \
                                `error`, `message`, `path` and `fieldErrors`.

                                **Status codes:** 200 read/update, 201 created, 204 deleted, \
                                400 invalid request, 404 not found, 405 wrong method, 409 conflict, \
                                415 wrong content type."""))
                .components(components);
    }

    private static ApiResponse error(String description, Map<String, Object> example) {
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))
                        .addExamples("example", new Example().value(example))));
    }

    /** LinkedHashMap keeps the fields in the same order the real API returns them. */
    private static Map<String, Object> body(
            int status, String error, String message, String path, List<Map<String, String>> fieldErrors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", TIMESTAMP);
        body.put("status", status);
        body.put("error", error);
        body.put("message", message);
        body.put("path", path);
        body.put("fieldErrors", fieldErrors);
        return body;
    }
}
