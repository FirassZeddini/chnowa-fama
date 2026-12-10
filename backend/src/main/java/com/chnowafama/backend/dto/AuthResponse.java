package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Authentication response carrying a signed JWT Bearer token and user profile. */
public record AuthResponse(
		@Schema(description = "JWT Bearer access token")
		String accessToken,

		@Schema(description = "Token scheme", example = "Bearer")
		String tokenType,

		@Schema(description = "Token lifetime in milliseconds", example = "86400000")
		long expiresInMs,

		@Schema(description = "Authenticated user profile")
		UserResponse user
) {
}
