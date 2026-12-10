package com.chnowafama.backend.controller;

import com.chnowafama.backend.config.OpenApiConfig;
import com.chnowafama.backend.dto.AuthResponse;
import com.chnowafama.backend.dto.ErrorResponse;
import com.chnowafama.backend.dto.LoginRequest;
import com.chnowafama.backend.dto.OrganizationRegisterRequest;
import com.chnowafama.backend.dto.StudentRegisterRequest;
import com.chnowafama.backend.dto.UserResponse;
import com.chnowafama.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Authentication endpoints for student/organization sign-up, login, and profile retrieval. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Student and organization registration, login, and profile endpoints")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register/student")
	@Operation(summary = "Register a student account", description = "Creates a new STUDENT user and returns a JWT Bearer token.")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Student account created"),
		@ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "409", description = "Email already registered", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<AuthResponse> registerStudent(
			@Valid @RequestBody StudentRegisterRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerStudent(request));
	}

	@PostMapping("/register/organization")
	@Operation(summary = "Register an organization account", description = "Creates a new ORGANIZER user and a PENDING organization awaiting admin approval.")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Organizer account and pending organization created"),
		@ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "409", description = "Email or organization name already exists", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<AuthResponse> registerOrganization(
			@Valid @RequestBody OrganizationRegisterRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerOrganization(request));
	}

	@PostMapping("/login")
	@Operation(summary = "Sign in", description = "Authenticates email and password and returns a JWT Bearer access token.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Authentication succeeded"),
		@ApiResponse(responseCode = "400", description = "Invalid request format", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Invalid email or password", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	@GetMapping("/me")
	@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
	@Operation(summary = "Get current user profile", description = "Returns the authenticated user profile and owned organization status if applicable.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Authenticated user profile returned"),
		@ApiResponse(responseCode = "401", description = "Missing or invalid JWT token", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	public ResponseEntity<UserResponse> me(Authentication authentication) {
		return ResponseEntity.ok(authService.getCurrentUser(authentication.getName()));
	}
}
