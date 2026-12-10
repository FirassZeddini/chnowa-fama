package com.chnowafama.backend.dto;

import com.chnowafama.backend.entity.ApprovalStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Admin request payload to approve or reject a registered organization. */
public record OrganizationApprovalRequest(
		@Schema(description = "Target approval decision (APPROVED or REJECTED)", example = "APPROVED")
		@NotNull(message = "Approval status is required")
		ApprovalStatus status
) {
}
