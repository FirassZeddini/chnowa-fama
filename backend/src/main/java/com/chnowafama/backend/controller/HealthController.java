package com.chnowafama.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exposes a basic health endpoint to verify API availability and OpenAPI docs. */
@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "Service availability check")
public class HealthController {

	@GetMapping
	@Operation(summary = "Check API health", description = "Returns the current status of the backend service.")
	@ApiResponse(responseCode = "200", description = "Backend service is up")
	public ResponseEntity<Map<String, String>> health() {
		return ResponseEntity.ok(Map.of(
				"status", "UP",
				"service", "chnowa-fama-backend"
		));
	}
}
