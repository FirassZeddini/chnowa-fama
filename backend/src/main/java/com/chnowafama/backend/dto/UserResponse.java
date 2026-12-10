package com.chnowafama.backend.dto;

import com.chnowafama.backend.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** Public user profile DTO (never includes password hashes). */
public record UserResponse(
		@Schema(description = "User identifier", example = "1")
		Long id,

		@Schema(description = "User full name", example = "Amine Ben Ali")
		String fullName,

		@Schema(description = "User email address", example = "amine.benali@example.com")
		String email,

		@Schema(description = "Assigned platform role", example = "STUDENT")
		UserRole role,

		@Schema(description = "Account creation timestamp (UTC)")
		Instant createdAt,

		@Schema(description = "Owned organization details when role is ORGANIZER; null otherwise")
		OrganizationSummaryResponse organization
) {
}
