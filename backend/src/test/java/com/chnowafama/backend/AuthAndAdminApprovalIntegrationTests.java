package com.chnowafama.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chnowafama.backend.dto.LoginRequest;
import com.chnowafama.backend.dto.OrganizationApprovalRequest;
import com.chnowafama.backend.dto.OrganizationRegisterRequest;
import com.chnowafama.backend.dto.StudentRegisterRequest;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.repository.OrganizationRepository;
import com.chnowafama.backend.repository.UserRepository;
import com.chnowafama.backend.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Focused integration tests for Phase 2 registration, JWT auth, /me, and admin approval. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndAdminApprovalIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private OrganizationRepository organizationRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	@BeforeEach
	void cleanDatabase() {
		organizationRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void registerStudentHashesPasswordReturnsJwtAndRejectsDuplicates() throws Exception {
		StudentRegisterRequest request = new StudentRegisterRequest(
				"Amine Ben Ali", "Amine@Example.com", "StrongPass123!");

		mockMvc.perform(post("/api/auth/register/student")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.user.email").value("amine@example.com"))
				.andExpect(jsonPath("$.user.role").value("STUDENT"))
				.andExpect(jsonPath("$.user.organization").doesNotExist())
				.andExpect(content().string(not(containsString("StrongPass123!"))))
				.andExpect(content().string(not(containsString("passwordHash"))));

		User saved = userRepository.findByEmailIgnoreCase("amine@example.com").orElseThrow();
		assertThat(saved.getPasswordHash()).isNotEqualTo("StrongPass123!");
		assertThat(passwordEncoder.matches("StrongPass123!", saved.getPasswordHash())).isTrue();

		mockMvc.perform(post("/api/auth/register/student")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isConflict());
	}

	@Test
	void registerStudentRejectsInvalidInput() throws Exception {
		StudentRegisterRequest invalid = new StudentRegisterRequest("A", "not-an-email", "short");

		mockMvc.perform(post("/api/auth/register/student")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(invalid)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.fullName").exists())
				.andExpect(jsonPath("$.fieldErrors.email").exists())
				.andExpect(jsonPath("$.fieldErrors.password").exists());
	}

	@Test
	void registerOrganizationStartsPendingLoginWorksAndMeRequiresAuth() throws Exception {
		OrganizationRegisterRequest orgRequest = new OrganizationRegisterRequest(
				"Sarra Trabelsi",
				"org@example.com",
				"StrongPass123!",
				"Cyber Club INSAT",
				"Student club organizing cybersecurity workshops and CTFs.");

		mockMvc.perform(post("/api/auth/register/organization")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(orgRequest)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.user.role").value("ORGANIZER"))
				.andExpect(jsonPath("$.user.organization.name").value("Cyber Club INSAT"))
				.andExpect(jsonPath("$.user.organization.approvalStatus").value("PENDING"));

		mockMvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new LoginRequest("org@example.com", "WrongPass!"))))
				.andExpect(status().isUnauthorized());

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new LoginRequest("org@example.com", "StrongPass123!"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andReturn();

		String token = extractToken(loginResult);

		mockMvc.perform(get("/api/auth/me")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("org@example.com"))
				.andExpect(jsonPath("$.role").value("ORGANIZER"))
				.andExpect(jsonPath("$.organization.approvalStatus").value("PENDING"));
	}

	@Test
	void adminApprovalRequiresAdminRoleAndUpdatesOrganizationStatus() throws Exception {
		MvcResult studentReg = mockMvc.perform(post("/api/auth/register/student")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(
								new StudentRegisterRequest("Student User", "student@example.com", "StrongPass123!"))))
				.andExpect(status().isCreated())
				.andReturn();
		String studentToken = extractToken(studentReg);

		MvcResult orgReg = mockMvc.perform(post("/api/auth/register/organization")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new OrganizationRegisterRequest(
								"Organizer User",
								"organizer@example.com",
								"StrongPass123!",
								"AI Society Tunisia",
								"Community organizing AI workshops for students."))))
				.andExpect(status().isCreated())
				.andReturn();
		JsonNode orgJson = objectMapper.readTree(orgReg.getResponse().getContentAsString());
		String organizerToken = orgJson.get("accessToken").asText();
		long organizationId = orgJson.get("user").get("organization").get("id").asLong();

		// Signed-out request -> 401
		mockMvc.perform(get("/api/admin/organizations"))
				.andExpect(status().isUnauthorized());

		// Student and Organizer cannot access admin endpoints -> 403
		mockMvc.perform(get("/api/admin/organizations")
						.header("Authorization", "Bearer " + studentToken))
				.andExpect(status().isForbidden());

		mockMvc.perform(patch("/api/admin/organizations/" + organizationId + "/approval")
						.header("Authorization", "Bearer " + organizerToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new OrganizationApprovalRequest(ApprovalStatus.APPROVED))))
				.andExpect(status().isForbidden());

		// Create an ADMIN user in DB to exercise admin authorization
		User admin = userRepository.save(new User(
				"Admin User",
				"admin@example.com",
				passwordEncoder.encode("AdminPass123!"),
				UserRole.ADMIN));
		String adminToken = jwtService.generateToken(admin);

		mockMvc.perform(get("/api/admin/organizations?status=PENDING")
						.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(organizationId))
				.andExpect(jsonPath("$[0].approvalStatus").value("PENDING"));

		// Setting PENDING is rejected with 400
		mockMvc.perform(patch("/api/admin/organizations/" + organizationId + "/approval")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new OrganizationApprovalRequest(ApprovalStatus.PENDING))))
				.andExpect(status().isBadRequest());

		// Unknown organization -> 404
		mockMvc.perform(patch("/api/admin/organizations/999999/approval")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new OrganizationApprovalRequest(ApprovalStatus.APPROVED))))
				.andExpect(status().isNotFound());

		// Approve organization -> 200
		mockMvc.perform(patch("/api/admin/organizations/" + organizationId + "/approval")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(new OrganizationApprovalRequest(ApprovalStatus.APPROVED))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.approvalStatus").value("APPROVED"));

		// Organizer's /me reflects the updated APPROVED status
		mockMvc.perform(get("/api/auth/me")
						.header("Authorization", "Bearer " + organizerToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.organization.approvalStatus").value("APPROVED"));
	}

	private String extractToken(MvcResult result) throws Exception {
		JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
		return root.get("accessToken").asText();
	}
}
