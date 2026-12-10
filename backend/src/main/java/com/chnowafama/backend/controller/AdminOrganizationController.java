package com.chnowafama.backend.controller;

import com.chnowafama.backend.config.OpenApiConfig;
import com.chnowafama.backend.dto.ErrorResponse;
import com.chnowafama.backend.dto.OrganizationApprovalRequest;
import com.chnowafama.backend.dto.OrganizationResponse;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.service.AdminOrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Admin-only endpoints for reviewing and approving organization accounts. */
@RestController
@RequestMapping("/api/admin/organizations")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
@Tag(name = "Admin Organizations", description = "Admin endpoints for inspecting and approving registered organizations")
public class AdminOrganizationController {

	private final AdminOrganizationService adminOrganizationService;

	public AdminOrganizationController(AdminOrganizationService adminOrganizationService) {
		this.adminOrganizationService = adminOrganizationService;
	}

	@GetMapping
	@Operation(summary = "List organizations", description = "Lists organizations for admin review, optionally filtered by approval status.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Organizations listed"),
		@ApiResponse(responseCode = "400", description = "Invalid status query parameter", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Authentication required", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "ADMIN role required", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<List<OrganizationResponse>> listOrganizations(
			@Parameter(description = "Optional approval status filter (PENDING, APPROVED, REJECTED)")
			@RequestParam(required = false) ApprovalStatus status) {
		return ResponseEntity.ok(adminOrganizationService.listOrganizations(status));
	}

	@PatchMapping("/{id}/approval")
	@Operation(summary = "Approve or reject an organization", description = "Updates an organization's approval status to APPROVED or REJECTED.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Organization approval updated"),
		@ApiResponse(responseCode = "400", description = "Invalid approval decision", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Authentication required", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "403", description = "ADMIN role required", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "404", description = "Organization not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<OrganizationResponse> updateApproval(
			@Parameter(description = "Organization ID", required = true) @PathVariable Long id,
			@Valid @RequestBody OrganizationApprovalRequest request) {
		return ResponseEntity.ok(adminOrganizationService.updateApprovalStatus(id, request.status()));
	}
}
