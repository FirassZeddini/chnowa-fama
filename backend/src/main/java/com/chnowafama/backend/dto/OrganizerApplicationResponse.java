package com.chnowafama.backend.dto;

import com.chnowafama.backend.entity.ApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/** Application details visible to the organization that owns the event. */
@Schema(description = "A student application submitted to an organization's event")
public record OrganizerApplicationResponse(
		Long id,
		Long studentId,
		String studentName,
		String studentEmail,
		Long eventId,
		String eventTitle,
		ApplicationStatus status,
		LocalDateTime submittedAt
) {
}
