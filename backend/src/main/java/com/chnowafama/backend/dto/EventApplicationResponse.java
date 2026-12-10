package com.chnowafama.backend.dto;

import com.chnowafama.backend.entity.ApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/** Confirmation returned after a student applies to an event. */
@Schema(description = "A submitted student application")
public record EventApplicationResponse(
		Long id,
		Long studentId,
		Long eventId,
		ApplicationStatus status,
		LocalDateTime submittedAt
) {
}
