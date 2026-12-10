package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Validated fields supplied by an organizer when creating an event. */
public record CreateEventRequest(
		@Schema(description = "Event title", example = "Student Cybersecurity CTF")
		@NotBlank(message = "Title is required")
		@Size(max = 180, message = "Title must be at most 180 characters")
		String title,

		@Schema(description = "Event description")
		@NotBlank(message = "Description is required")
		@Size(max = 3000, message = "Description must be at most 3000 characters")
		String description,

		@Schema(description = "Event category", example = "CTF")
		@NotBlank(message = "Category is required")
		@Size(max = 60, message = "Category must be at most 60 characters")
		String category,

		@Schema(description = "Optional event image URL", example = "https://example.com/event.jpg")
		@Size(max = 500, message = "Image URL must be at most 500 characters")
		String imageUrl,

		@Schema(description = "Optional event price; defaults to zero", example = "0.00")
		@DecimalMin(value = "0.00", message = "Price cannot be negative")
		@Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer and 2 decimal digits")
		BigDecimal price,

		@Schema(description = "Event location", example = "INSAT, Tunis")
		@NotBlank(message = "Location is required")
		@Size(max = 180, message = "Location must be at most 180 characters")
		String location,

		@Schema(description = "Application deadline", example = "2027-03-01T23:59:00")
		@NotNull(message = "Application deadline is required")
		LocalDateTime applicationDeadline,

		@Schema(description = "Event start date and time", example = "2027-03-10T09:00:00")
		@NotNull(message = "Start date is required")
		LocalDateTime startDate,

		@Schema(description = "Optional event end date and time", example = "2027-03-10T17:00:00")
		LocalDateTime endDate
) {
}
