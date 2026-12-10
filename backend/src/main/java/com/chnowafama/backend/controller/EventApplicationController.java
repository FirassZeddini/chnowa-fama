package com.chnowafama.backend.controller;

import com.chnowafama.backend.config.OpenApiConfig;
import com.chnowafama.backend.dto.ErrorResponse;
import com.chnowafama.backend.dto.EventApplicationResponse;
import com.chnowafama.backend.security.CustomUserDetails;
import com.chnowafama.backend.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Student-only endpoint for applying to an event. */
@RestController
@RequestMapping("/api/events/{eventId}/applications")
@PreAuthorize("hasRole('STUDENT')")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@Tag(name = "Event Applications", description = "Student event application submission")
public class EventApplicationController {

	private final ApplicationService applicationService;

	public EventApplicationController(ApplicationService applicationService) {
		this.applicationService = applicationService;
	}

	@PostMapping
	@Operation(
			summary = "Apply to an event",
			description = "Submits an application for the authenticated student. A student can apply only once "
					+ "per event and must apply before the event's application deadline."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Application submitted",
				content = @Content(schema = @Schema(implementation = EventApplicationResponse.class))),
		@ApiResponse(responseCode = "400", description = "The application deadline has passed",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "STUDENT role required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Event not found",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "409", description = "Student has already applied to this event",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<EventApplicationResponse> applyToEvent(
			@Parameter(description = "Event identifier", required = true)
			@PathVariable Long eventId,
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		EventApplicationResponse application =
				applicationService.submitApplication(authenticatedUser.getId(), eventId);
		return ResponseEntity.status(HttpStatus.CREATED).body(application);
	}
}
