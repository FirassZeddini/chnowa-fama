package com.chnowafama.backend.dto;

import com.chnowafama.backend.entity.ApprovalStatus;
import io.swagger.v3.oas.annotations.media.Schema;

/** Summary of an organizer's organization profile included in user responses. */
public record OrganizationSummaryResponse(
		@Schema(description = "Organization identifier", example = "1")
		Long id,

		@Schema(description = "Organization name", example = "Securinets INSAT")
		String name,

		@Schema(description = "Organization description")
		String description,

		@Schema(description = "Current admin approval status", example = "PENDING")
		ApprovalStatus approvalStatus
) {
}
