package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Organizer decision for a pending student application. */
public record ReviewApplicationRequest(
		@Schema(description = "Decision for the application", example = "ACCEPTED")
		@NotNull(message = "Decision is required")
		ApplicationDecision decision
) {
}
