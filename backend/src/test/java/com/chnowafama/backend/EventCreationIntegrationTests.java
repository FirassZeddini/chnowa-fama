package com.chnowafama.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chnowafama.backend.dto.CreateEventRequest;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.Event;
import com.chnowafama.backend.entity.Organization;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.repository.EventRepository;
import com.chnowafama.backend.repository.OrganizationRepository;
import com.chnowafama.backend.repository.UserRepository;
import com.chnowafama.backend.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Integration tests for event creation, validation, and endpoint authorization. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventCreationIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private OrganizationRepository organizationRepository;

	@Autowired
	private EventRepository eventRepository;

	@Autowired
	private JwtService jwtService;

	@BeforeEach
	void cleanBeforeEachTest() {
		cleanDatabase();
	}

	@AfterEach
	void cleanAfterEachTest() {
		cleanDatabase();
	}

	private void cleanDatabase() {
		eventRepository.deleteAll();
		organizationRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void approvedOrganizerCreatesEventForTheirOwnOrganization() throws Exception {
		Organization ownedOrganization = createOrganization("owner@example.com", ApprovalStatus.APPROVED);
		Organization otherOrganization = createOrganization("other@example.com", ApprovalStatus.APPROVED);
		String token = tokenFor(ownedOrganization.getOwner());

		ObjectNode requestBody = objectMapper.valueToTree(validRequest());
		requestBody.put("organizationId", otherOrganization.getId());

		MvcResult result = mockMvc.perform(post("/api/events")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(requestBody)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.title").value("Student Cybersecurity CTF"))
				.andExpect(jsonPath("$.price").value(25.50))
				.andExpect(jsonPath("$.organizationId").value(ownedOrganization.getId()))
				.andReturn();

		JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
		Event savedEvent = eventRepository.findById(response.get("id").asLong()).orElseThrow();
		assertThat(savedEvent.getOrganization().getId()).isEqualTo(ownedOrganization.getId());
		assertThat(savedEvent.getPrice()).isEqualByComparingTo("25.50");
	}

	@Test
	void pendingOrganizerCannotCreateEvent() throws Exception {
		Organization organization = createOrganization("pending@example.com", ApprovalStatus.PENDING);

		mockMvc.perform(post("/api/events")
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(validRequest())))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Organization must be approved before creating events"));

		assertThat(eventRepository.count()).isZero();
	}

	@Test
	void studentCannotCreateEvent() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);

		mockMvc.perform(post("/api/events")
						.header("Authorization", "Bearer " + tokenFor(student))
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(validRequest())))
				.andExpect(status().isForbidden());

		assertThat(eventRepository.count()).isZero();
	}

	@Test
	void signedOutUserCannotCreateEvent() throws Exception {
		mockMvc.perform(post("/api/events")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(validRequest())))
				.andExpect(status().isUnauthorized());

		assertThat(eventRepository.count()).isZero();
	}

	@Test
	void organizerCannotCreateEventWithInvalidInput() throws Exception {
		Organization organization = createOrganization("invalid@example.com", ApprovalStatus.APPROVED);
		CreateEventRequest invalidRequest = new CreateEventRequest(
				" ",
				"",
				"CTF",
				null,
				new BigDecimal("-1.00"),
				"INSAT, Tunis",
				null,
				LocalDateTime.of(2027, 3, 10, 9, 0),
				null
		);

		mockMvc.perform(post("/api/events")
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(invalidRequest)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.title").exists())
				.andExpect(jsonPath("$.fieldErrors.description").exists())
				.andExpect(jsonPath("$.fieldErrors.price").exists())
				.andExpect(jsonPath("$.fieldErrors.applicationDeadline").exists());

		assertThat(eventRepository.count()).isZero();
	}

	private CreateEventRequest validRequest() {
		return new CreateEventRequest(
				"Student Cybersecurity CTF",
				"A cybersecurity competition for students.",
				"CTF",
				"https://example.com/ctf.jpg",
				new BigDecimal("25.50"),
				"INSAT, Tunis",
				LocalDateTime.of(2027, 3, 1, 23, 59),
				LocalDateTime.of(2027, 3, 10, 9, 0),
				LocalDateTime.of(2027, 3, 10, 17, 0)
		);
	}

	private Organization createOrganization(String email, ApprovalStatus approvalStatus) {
		User organizer = createUser(email, UserRole.ORGANIZER);
		Organization organization = new Organization("Organization " + email, "Student organization", organizer);
		organization.setApprovalStatus(approvalStatus);
		return organizationRepository.save(organization);
	}

	private User createUser(String email, UserRole role) {
		return userRepository.save(new User("Test User", email, "test-password-hash", role));
	}

	private String tokenFor(User user) {
		return jwtService.generateToken(user);
	}
}
