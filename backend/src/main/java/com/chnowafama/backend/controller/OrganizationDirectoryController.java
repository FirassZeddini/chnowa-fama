package com.chnowafama.backend.controller;

import com.chnowafama.backend.dto.OrganizationDirectoryResponse;
import com.chnowafama.backend.service.OrganizationDirectoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public endpoint for browsing approved organizations. */
@RestController
@RequestMapping("/api/organizations")
@Tag(name = "Organizations", description = "Public directory of approved organizations")
public class OrganizationDirectoryController {

	private final OrganizationDirectoryService organizationDirectoryService;

	public OrganizationDirectoryController(OrganizationDirectoryService organizationDirectoryService) {
		this.organizationDirectoryService = organizationDirectoryService;
	}

	@GetMapping
	@Operation(
			summary = "List approved organizations",
			description = "Returns public profiles for approved organizations, sorted by name.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Approved organizations listed",
				content = @Content(array = @ArraySchema(
						schema = @Schema(implementation = OrganizationDirectoryResponse.class))))
	})
	public ResponseEntity<List<OrganizationDirectoryResponse>> listApprovedOrganizations() {
		return ResponseEntity.ok(organizationDirectoryService.listApprovedOrganizations());
	}
}
