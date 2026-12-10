package com.chnowafama.backend.service;

import com.chnowafama.backend.config.JwtProperties;
import com.chnowafama.backend.dto.AuthResponse;
import com.chnowafama.backend.dto.LoginRequest;
import com.chnowafama.backend.dto.OrganizationRegisterRequest;
import com.chnowafama.backend.dto.OrganizationSummaryResponse;
import com.chnowafama.backend.dto.StudentRegisterRequest;
import com.chnowafama.backend.dto.UserResponse;
import com.chnowafama.backend.entity.Organization;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.exception.ConflictException;
import com.chnowafama.backend.exception.ResourceNotFoundException;
import com.chnowafama.backend.repository.OrganizationRepository;
import com.chnowafama.backend.repository.UserRepository;
import com.chnowafama.backend.security.JwtService;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Handles student and organization registration, login, and current-user profile retrieval. */
@Service
public class AuthService {

	private final UserRepository userRepository;
	private final OrganizationRepository organizationRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final JwtProperties jwtProperties;

	public AuthService(
			UserRepository userRepository,
			OrganizationRepository organizationRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			JwtProperties jwtProperties) {
		this.userRepository = userRepository;
		this.organizationRepository = organizationRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.jwtProperties = jwtProperties;
	}

	@Transactional
	public AuthResponse registerStudent(StudentRegisterRequest request) {
		String email = normalizeEmail(request.email());
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new ConflictException("An account with this email already exists");
		}

		User student = userRepository.save(new User(
				request.fullName().trim(),
				email,
				passwordEncoder.encode(request.password()),
				UserRole.STUDENT
		));
		return buildAuthResponse(student, null);
	}

	@Transactional
	public AuthResponse registerOrganization(OrganizationRegisterRequest request) {
		String email = normalizeEmail(request.email());
		String orgName = request.organizationName().trim();

		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new ConflictException("An account with this email already exists");
		}
		if (organizationRepository.existsByNameIgnoreCase(orgName)) {
			throw new ConflictException("An organization with this name already exists");
		}

		User organizer = userRepository.save(new User(
				request.fullName().trim(),
				email,
				passwordEncoder.encode(request.password()),
				UserRole.ORGANIZER
		));

		Organization organization = organizationRepository.save(new Organization(
				orgName,
				request.organizationDescription().trim(),
				organizer
		));

		return buildAuthResponse(organizer, organization);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		String email = normalizeEmail(request.email());
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(email, request.password()));

		User user = userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("User account not found"));

		Organization organization = loadOrganizationIfOrganizer(user);
		return buildAuthResponse(user, organization);
	}

	@Transactional(readOnly = true)
	public UserResponse getCurrentUser(String email) {
		User user = userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
		Organization organization = loadOrganizationIfOrganizer(user);
		return toUserResponse(user, organization);
	}

	private Organization loadOrganizationIfOrganizer(User user) {
		if (user.getRole() != UserRole.ORGANIZER) {
			return null;
		}
		return organizationRepository.findByOwnerId(user.getId()).orElse(null);
	}

	private AuthResponse buildAuthResponse(User user, Organization organization) {
		String token = jwtService.generateToken(user);
		return new AuthResponse(
				token,
				"Bearer",
				jwtProperties.getExpirationMs(),
				toUserResponse(user, organization)
		);
	}

	private UserResponse toUserResponse(User user, Organization organization) {
		OrganizationSummaryResponse orgSummary = organization == null
				? null
				: new OrganizationSummaryResponse(
						organization.getId(),
						organization.getName(),
						organization.getDescription(),
						organization.getApprovalStatus()
				);
		return new UserResponse(
				user.getId(),
				user.getFullName(),
				user.getEmail(),
				user.getRole(),
				user.getCreatedAt(),
				orgSummary
		);
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
