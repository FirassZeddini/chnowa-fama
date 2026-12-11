package com.chnowafama.backend.controller;

import com.chnowafama.backend.config.OpenApiConfig;
import com.chnowafama.backend.dto.ErrorResponse;
import com.chnowafama.backend.dto.EventApplicationResponse;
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
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Student-only endpoints for viewing and withdrawing personal event applications. */
@RestController
@RequestMapping("/api/applications")
@PreAuthorize("hasRole('STUDENT')")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@Tag(name = "Student Applications", description = "View and withdraw the authenticated student's applications")
public class StudentApplicationController {

	private final ApplicationService applicationService;

	public StudentApplicationController(ApplicationService applicationService) {
		this.applicationService = applicationService;
	}

	@GetMapping("/me")
	@Operation(
			summary = "List my applications",
			description = "Returns the authenticated student's applications, newest submissions first."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Applications listed",
				content = @Content(array = @ArraySchema(
						schema = @Schema(implementation = EventApplicationResponse.class)))),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "STUDENT role required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<List<EventApplicationResponse>> listMyApplications(
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		return ResponseEntity.ok(applicationService.listStudentApplications(authenticatedUser.getId()));
	}

	@PatchMapping("/{applicationId}/withdraw")
	@Operation(
			summary = "Withdraw my pending application",
			description = "Changes the authenticated student's pending application to WITHDRAWN without deleting it."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Application withdrawn",
				content = @Content(schema = @Schema(implementation = EventApplicationResponse.class))),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "STUDENT role required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Application not found for this student",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "409", description = "Only pending applications can be withdrawn",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<EventApplicationResponse> withdrawApplication(
			@Parameter(description = "Application identifier", required = true)
			@PathVariable Long applicationId,
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		return ResponseEntity.ok(
				applicationService.withdrawApplication(authenticatedUser.getId(), applicationId));
	}

	@DeleteMapping("/{applicationId}")
	@Operation(
		summary = "Delete my withdrawn application",
		description = "Permanently deletes the authenticated student's withdrawn application. "
				+ "Only withdrawn applications can be deleted."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Withdrawn application deleted"),
		@ApiResponse(responseCode = "401", description = "Authentication required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "STUDENT role required",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Application not found for this student",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "409", description = "Only withdrawn applications can be deleted",
				content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<Void> deleteWithdrawnApplication(
			@Parameter(description = "Application identifier", required = true)
			@PathVariable Long applicationId,
			@AuthenticationPrincipal CustomUserDetails authenticatedUser) {
		applicationService.deleteWithdrawnApplication(authenticatedUser.getId(), applicationId);
		return ResponseEntity.noContent().build();
	}
}
