package com.chnowafama.backend.controller;

import com.chnowafama.backend.config.OpenApiConfig;
import com.chnowafama.backend.dto.ErrorResponse;
import com.chnowafama.backend.dto.OrganizerApplicationResponse;
import com.chnowafama.backend.dto.ReviewApplicationRequest;
import com.chnowafama.backend.security.CustomUserDetails;
import com.chnowafama.backend.service.ApplicationService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Approved-organizer endpoints for reviewing applications to their events. */
@RestController
@RequestMapping("/api/organizer/applications")
@PreAuthorize("hasRole('ORGANIZER')")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@Tag(
		name = "Organizer Applications",
		description = "Review applications submitted to the authenticated organization's events")
public class OrganizerApplicationController {

	private final ApplicationService applicationService;

	public OrganizerApplicationController(ApplicationService applicationService) {
		this.applicationService = applicationService;
	}

	@GetMapping
	@Operation(
			summary = "List applications for my organization's events",
			description = "Returns applications for events owned by the authenticated, approved organization.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Applications listed",
				content = @Content(array = @ArraySchema(
						schema = @Schema(implementation = OrganizerApplicationResponse.class)))),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "Approved ORGANIZER account required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Organization not found",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<List<OrganizerApplicationResponse>> listApplications(
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		return ResponseEntity.ok(applicationService.listOrganizationApplications(authenticatedUser.getId()));
	}

	@PatchMapping("/{applicationId}/decision")
	@Operation(
			summary = "Accept or reject a pending application",
			description = "Updates a pending application for an event owned by the authenticated organization.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Application decision recorded",
				content = @Content(schema = @Schema(implementation = OrganizerApplicationResponse.class))),
		@ApiResponse(responseCode = "400", description = "Decision must be ACCEPTED or REJECTED",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "Approved ORGANIZER account required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Application not found for this organization",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "409", description = "Only pending applications can be reviewed",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<OrganizerApplicationResponse> decideApplication(
			@Parameter(description = "Application identifier", required = true)
			@PathVariable Long applicationId,
			@Valid @RequestBody ReviewApplicationRequest request,
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		return ResponseEntity.ok(applicationService.reviewApplication(
				authenticatedUser.getId(), applicationId, request.decision()));
	}
}
