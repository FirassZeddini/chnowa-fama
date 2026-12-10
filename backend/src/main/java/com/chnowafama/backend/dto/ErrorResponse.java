package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

/** Standard JSON error response returned across all API error handlers. */
public record ErrorResponse(
		@Schema(description = "Timestamp when the error occurred (UTC)")
		Instant timestamp,

		@Schema(description = "HTTP status code", example = "400")
		int status,

		@Schema(description = "HTTP status reason", example = "Bad Request")
		String error,

		@Schema(description = "Human-readable error message", example = "Validation failed")
		String message,

		@Schema(description = "Request path", example = "/api/auth/register/student")
		String path,

		@Schema(description = "Optional per-field validation messages")
		Map<String, String> fieldErrors
) {
}
