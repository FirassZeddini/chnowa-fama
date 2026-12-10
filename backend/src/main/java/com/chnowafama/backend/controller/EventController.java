package com.chnowafama.backend.controller;

import com.chnowafama.backend.config.OpenApiConfig;
import com.chnowafama.backend.dto.CreateEventRequest;
import com.chnowafama.backend.dto.ErrorResponse;
import com.chnowafama.backend.dto.EventBrowseResponse;
import com.chnowafama.backend.dto.EventResponse;
import com.chnowafama.backend.security.CustomUserDetails;
import com.chnowafama.backend.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Public event browsing and organizer-only event creation endpoints. */
@RestController
@RequestMapping("/api/events")
@Tag(name = "Events", description = "Public event browsing and organizer event creation")
public class EventController {

	private final EventService eventService;

	public EventController(EventService eventService) {
		this.eventService = eventService;
	}

	@GetMapping
	@Operation(
			summary = "Browse public events",
			description = "Lists events owned by approved organizations. Text search checks the event title, "
					+ "description, location, and organization name."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Public events listed",
				content = @Content(array = @ArraySchema(schema = @Schema(implementation = EventBrowseResponse.class)))),
		@ApiResponse(responseCode = "400", description = "Invalid price or sort filter",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<List<EventBrowseResponse>> listEvents(
			@Parameter(description = "Case-insensitive text searched in title, description, location, and organization name")
			@RequestParam(required = false) String search,
			@Parameter(description = "Case-insensitive exact category filter")
			@RequestParam(required = false) String category,
			@Parameter(
					description = "Price filter: all events, free events, or paid events",
					schema = @Schema(allowableValues = {"all", "free", "paid"}, defaultValue = "all"))
			@RequestParam(defaultValue = "all") String price,
			@Parameter(
					description = "Sort by soonest start date or newest creation date",
					schema = @Schema(allowableValues = {"soonest", "newest"}, defaultValue = "soonest"))
			@RequestParam(defaultValue = "soonest") String sort) {
		return ResponseEntity.ok(eventService.listPublicEvents(search, category, price, sort));
	}

	@GetMapping("/{id}")
	@Operation(
			summary = "Get a public event",
			description = "Returns an event only when its organization is approved."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Event returned",
				content = @Content(schema = @Schema(implementation = EventBrowseResponse.class))),
		@ApiResponse(responseCode = "404", description = "Event not found",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<EventBrowseResponse> getEvent(
			@Parameter(description = "Event identifier", required = true)
			@PathVariable Long id) {
		return ResponseEntity.ok(eventService.getPublicEvent(id));
	}

	@PostMapping
	@PreAuthorize("hasRole('ORGANIZER')")
	@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
	@Operation(
			summary = "Create an event",
			description = "Creates an event for the authenticated organizer's approved organization. "
					+ "The organization is derived from the signed-in user and is not accepted in the request body."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Event created",
				content = @Content(schema = @Schema(implementation = EventResponse.class))),
		@ApiResponse(responseCode = "400", description = "Invalid event data",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "ORGANIZER role and an approved organization are required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Organization not found",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<EventResponse> createEvent(
			@Valid @RequestBody CreateEventRequest request,
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		EventResponse createdEvent = eventService.createEvent(authenticatedUser.getId(), request);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdEvent);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ORGANIZER')")
	@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
	@Operation(
			summary = "Update an event",
			description = "Replaces an event's editable fields. Only its owning approved organization can update it."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Event updated",
				content = @Content(schema = @Schema(implementation = EventResponse.class))),
		@ApiResponse(responseCode = "400", description = "Invalid event data",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "ORGANIZER role, approval, and event ownership are required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Event or organization not found",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<EventResponse> updateEvent(
			@Parameter(description = "Event identifier", required = true)
			@PathVariable Long id,
			@Valid @RequestBody CreateEventRequest request,
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		return ResponseEntity.ok(eventService.updateEvent(authenticatedUser.getId(), id, request));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ORGANIZER')")
	@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
	@Operation(
			summary = "Delete an event",
			description = "Deletes an event. Only its owning approved organization can delete it."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Event deleted"),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "ORGANIZER role, approval, and event ownership are required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Event or organization not found",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<Void> deleteEvent(
			@Parameter(description = "Event identifier", required = true)
			@PathVariable Long id,
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		eventService.deleteEvent(authenticatedUser.getId(), id);
		return ResponseEntity.noContent().build();
	}
}
