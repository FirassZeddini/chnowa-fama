package com.chnowafama.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import com.fasterxml.jackson.databind.ObjectMapper;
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

/** Integration tests for organizer event updates and deletions. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventManagementIntegrationTests {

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
	void approvedOwnerCanUpdateTheirEvent() throws Exception {
		Organization organization = createOrganization("owner@example.com", ApprovalStatus.APPROVED);
		Event event = createEvent(organization);

		mockMvc.perform(put("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(updateRequest())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(event.getId()))
				.andExpect(jsonPath("$.title").value("Updated student CTF"))
				.andExpect(jsonPath("$.category").value("WORKSHOP"))
				.andExpect(jsonPath("$.price").value(45.50))
				.andExpect(jsonPath("$.organizationId").value(organization.getId()));

		Event updated = eventRepository.findById(event.getId()).orElseThrow();
		assertThat(updated.getDescription()).isEqualTo("Updated event description");
		assertThat(updated.getLocation()).isEqualTo("Sousse");
		assertThat(updated.getEndDate()).isEqualTo(LocalDateTime.of(2027, 4, 12, 17, 0));
	}

	@Test
	void approvedOwnerCanDeleteTheirEvent() throws Exception {
		Organization organization = createOrganization("owner@example.com", ApprovalStatus.APPROVED);
		Event event = createEvent(organization);

		mockMvc.perform(delete("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner())))
				.andExpect(status().isNoContent());

		assertThat(eventRepository.existsById(event.getId())).isFalse();
	}

	@Test
	void missingEventsReturnNotFoundForUpdateAndDelete() throws Exception {
		Organization organization = createOrganization("owner@example.com", ApprovalStatus.APPROVED);
		String token = tokenFor(organization.getOwner());

		mockMvc.perform(put("/api/events/999999")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(updateRequest())))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/events/999999")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isNotFound());
	}

	@Test
	void differentApprovedOrganizationCannotUpdateOrDeleteEvent() throws Exception {
		Organization owner = createOrganization("owner@example.com", ApprovalStatus.APPROVED);
		Organization other = createOrganization("other@example.com", ApprovalStatus.APPROVED);
		Event event = createEvent(owner);
		String token = tokenFor(other.getOwner());

		mockMvc.perform(put("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(updateRequest())))
				.andExpect(status().isForbidden());

		mockMvc.perform(delete("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());

		assertThat(eventRepository.findById(event.getId()).orElseThrow().getTitle())
				.isEqualTo("Original event");
	}

	@Test
	void unapprovedOrganizationCannotUpdateOrDeleteEvent() throws Exception {
		Organization organization = createOrganization("pending@example.com", ApprovalStatus.PENDING);
		Event event = createEvent(organization);
		String token = tokenFor(organization.getOwner());

		mockMvc.perform(put("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(updateRequest())))
				.andExpect(status().isForbidden());

		mockMvc.perform(delete("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());

		assertThat(eventRepository.existsById(event.getId())).isTrue();
	}

	@Test
	void nonOrganizerCannotUpdateOrDeleteEvent() throws Exception {
		Organization organization = createOrganization("owner@example.com", ApprovalStatus.APPROVED);
		Event event = createEvent(organization);
		User student = userRepository.save(
				new User("Student User", "student@example.com", "test-password-hash", UserRole.STUDENT));
		String token = tokenFor(student);

		mockMvc.perform(put("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(updateRequest())))
				.andExpect(status().isForbidden());

		mockMvc.perform(delete("/api/events/" + event.getId())
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());

		assertThat(eventRepository.existsById(event.getId())).isTrue();
	}

	private Organization createOrganization(String email, ApprovalStatus approvalStatus) {
		User organizer = userRepository.save(
				new User("Test Organizer", email, "test-password-hash", UserRole.ORGANIZER));
		Organization organization = new Organization("Organization " + email, "Student organization", organizer);
		organization.setApprovalStatus(approvalStatus);
		return organizationRepository.save(organization);
	}

	private Event createEvent(Organization organization) {
		return eventRepository.save(new Event(
				"Original event",
				"Original description",
				"CTF",
				null,
				BigDecimal.ZERO,
				"Tunis",
				LocalDateTime.of(2027, 4, 1, 23, 59),
				LocalDateTime.of(2027, 4, 10, 9, 0),
				LocalDateTime.of(2027, 4, 10, 17, 0),
				organization
		));
	}

	private CreateEventRequest updateRequest() {
		return new CreateEventRequest(
				"Updated student CTF",
				"Updated event description",
				"WORKSHOP",
				"https://example.com/updated.jpg",
				new BigDecimal("45.50"),
				"Sousse",
				LocalDateTime.of(2027, 4, 5, 23, 59),
				LocalDateTime.of(2027, 4, 12, 9, 0),
				LocalDateTime.of(2027, 4, 12, 17, 0)
		);
	}

	private String tokenFor(User user) {
		return jwtService.generateToken(user);
	}
}
