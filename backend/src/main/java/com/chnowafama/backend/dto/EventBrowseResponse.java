package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Public event data returned by event browsing endpoints. */
@Schema(description = "Event details with its public organization summary")
public record EventBrowseResponse(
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
		OrganizationSummary organization
) {
	@Schema(description = "Public organization details")
	public record OrganizationSummary(
			Long id,
			String name
	) {
	}
}
