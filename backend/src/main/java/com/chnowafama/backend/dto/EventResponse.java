package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Event details returned after creation without exposing the persistence entity. */
public record EventResponse(
		@Schema(description = "Created event identifier", example = "12")
		Long id,

		String title,
		String description,
		String category,
		String imageUrl,
		BigDecimal price,
		String location,
		LocalDateTime applicationDeadline,
		LocalDateTime startDate,
		LocalDateTime endDate,
		LocalDateTime createdAt,
		@Schema(description = "Organization that owns the event", example = "3")
		Long organizationId
) {
}
