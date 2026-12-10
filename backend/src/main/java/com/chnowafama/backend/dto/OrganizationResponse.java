package com.chnowafama.backend.dto;

import com.chnowafama.backend.entity.ApprovalStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** Detailed organization response used by admin approval endpoints. */
public record OrganizationResponse(
		@Schema(description = "Organization identifier", example = "1")
		Long id,

		@Schema(description = "Organization name", example = "Securinets INSAT")
		String name,

		@Schema(description = "Organization description")
		String description,

		@Schema(description = "Current approval status", example = "PENDING")
		ApprovalStatus approvalStatus,

		@Schema(description = "Organization creation timestamp (UTC)")
		Instant createdAt,

		@Schema(description = "Owner user identifier", example = "2")
		Long ownerId,

		@Schema(description = "Owner full name", example = "Sarra Trabelsi")
		String ownerName,

		@Schema(description = "Owner email address", example = "contact@techclub.example.com")
		String ownerEmail
) {
}
