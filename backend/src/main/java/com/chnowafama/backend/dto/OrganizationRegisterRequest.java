package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request payload for registering an organizer account together with a pending organization profile. */
public record OrganizationRegisterRequest(
		@Schema(description = "Full name of the organization representative", example = "Sarra Trabelsi")
		@NotBlank(message = "Full name is required")
		@Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
		String fullName,

		@Schema(description = "Representative email address", example = "contact@techclub.example.com")
		@NotBlank(message = "Email is required")
		@Email(message = "Email must be valid")
		@Size(max = 190, message = "Email must not exceed 190 characters")
		String email,

		@Schema(description = "Account password (at least 8 characters)", example = "StrongPass123!")
		@NotBlank(message = "Password is required")
		@Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
		String password,

		@Schema(description = "Public name of the student organization or club", example = "Securinets INSAT")
		@NotBlank(message = "Organization name is required")
		@Size(min = 2, max = 150, message = "Organization name must be between 2 and 150 characters")
		String organizationName,

		@Schema(description = "Short description of the organization and its events", example = "Student cybersecurity club organizing CTFs and workshops.")
		@NotBlank(message = "Organization description is required")
		@Size(min = 10, max = 1000, message = "Organization description must be between 10 and 1000 characters")
		String organizationDescription
) {
}
