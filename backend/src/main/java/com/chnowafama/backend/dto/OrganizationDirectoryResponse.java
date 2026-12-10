package com.chnowafama.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Public profile details for an approved organization. */
@Schema(description = "Public details for an approved organization")
public record OrganizationDirectoryResponse(
		Long id,
		String name,
		String description
) {
}
