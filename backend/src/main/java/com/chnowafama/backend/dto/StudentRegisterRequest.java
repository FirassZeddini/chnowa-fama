package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request payload for registering a new student account. */
public record StudentRegisterRequest(
		@Schema(description = "Full name of the student", example = "Amine Ben Ali")
		@NotBlank(message = "Full name is required")
		@Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
		String fullName,

		@Schema(description = "Student email address", example = "amine.benali@example.com")
		@NotBlank(message = "Email is required")
		@Email(message = "Email must be valid")
		@Size(max = 190, message = "Email must not exceed 190 characters")
		String email,

		@Schema(description = "Account password (at least 8 characters)", example = "StrongPass123!")
		@NotBlank(message = "Password is required")
		@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
		String password
) {
}
