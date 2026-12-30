package com.pulseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

/**
 * The one JSON shape used for every error the API returns, so clients and
 * tests can rely on the same fields whatever went wrong.
 *
 * @param fieldErrors one entry per invalid field; empty unless validation failed
 */
@Schema(description = "The body returned for every error.")
public record ErrorResponse(
        @Schema(description = "When the error happened (UTC).", example = "2026-12-30T10:15:30.123Z")
        Instant timestamp,
        @Schema(description = "HTTP status code.", example = "400")
        int status,
        @Schema(description = "HTTP status text.", example = "Bad Request")
        String error,
        @Schema(description = "What went wrong.", example = "Validation failed")
        String message,
        @Schema(description = "The requested path.", example = "/api/v1/categories")
        String path,
        @Schema(description = "One entry per invalid field. Empty unless validation failed.")
        List<FieldError> fieldErrors) {

    public record FieldError(
            @Schema(description = "Name of the invalid field.", example = "name") String field,
            @Schema(description = "Why it is invalid.", example = "name is required") String message) {
    }
}
