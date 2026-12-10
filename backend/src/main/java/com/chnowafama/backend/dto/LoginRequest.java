package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Credentials payload for authenticating an existing user. */
public record LoginRequest(
		@Schema(description = "Registered email address", example = "amine.benali@example.com")
		@NotBlank(message = "Email is required")
		@Email(message = "Email must be valid")
		String email,

		@Schema(description = "Account password", example = "StrongPass123!")
		@NotBlank(message = "Password is required")
		String password
) {
}
