package com.chnowafama.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.Event;
import com.chnowafama.backend.entity.Organization;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.repository.EventRepository;
import com.chnowafama.backend.repository.OrganizationRepository;
import com.chnowafama.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Integration tests for public event browsing and filtering. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventBrowsingIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private OrganizationRepository organizationRepository;

	@Autowired
	private EventRepository eventRepository;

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
	void publicListFiltersApprovedEventsAndSortsSoonestFirst() throws Exception {
		Organization securinets = createOrganization("Securinets INSAT", ApprovalStatus.APPROVED);
		Organization designClub = createOrganization("Design Club ENIT", ApprovalStatus.APPROVED);
		Organization pendingOrganization = createOrganization("Pending Club", ApprovalStatus.PENDING);

		Event freeCtf = createEvent(
				securinets, "Student CTF", "Cybersecurity puzzles", "CTF", "0.00",
				LocalDateTime.of(2027, 3, 10, 9, 0));
		Event paidCtf = createEvent(
				securinets, "Advanced CTF", "Advanced puzzles", "CTF", "20.00",
				LocalDateTime.of(2027, 3, 20, 9, 0));
		Event workshop = createEvent(
				designClub, "Design workshop", "A design session", "WORKSHOP", "0.00",
				LocalDateTime.of(2027, 3, 5, 9, 0));
		createEvent(
				pendingOrganization, "Hidden CTF", "Not public", "CTF", "0.00",
				LocalDateTime.of(2027, 3, 1, 9, 0));

		MvcResult allEvents = mockMvc.perform(get("/api/events"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(workshop.getId()))
				.andExpect(jsonPath("$[1].id").value(freeCtf.getId()))
				.andExpect(jsonPath("$[2].id").value(paidCtf.getId()))
				.andExpect(jsonPath("$.length()").value(3))
				.andReturn();

		JsonNode workshopResponse = objectMapper.readTree(allEvents.getResponse().getContentAsString()).get(0);
		assertThat(workshopResponse.path("organization").path("name").asText())
				.isEqualTo("Design Club ENIT");

		mockMvc.perform(get("/api/events")
						.param("search", "SECURINETS")
						.param("category", "ctf")
						.param("price", "free"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(freeCtf.getId()));

		mockMvc.perform(get("/api/events")
						.param("search", "Securinets")
						.param("category", "CTF")
						.param("price", "paid"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(paidCtf.getId()));
	}

	@Test
	void publicListCanSortNewestFirst() throws Exception {
		Organization organization = createOrganization("Approved Club", ApprovalStatus.APPROVED);
		Event oldest = createEvent(
				organization, "Old event", "Description", "CTF", "0.00",
				LocalDateTime.of(2027, 3, 1, 9, 0));
		Event newest = createEvent(
				organization, "New event", "Description", "CTF", "0.00",
				LocalDateTime.of(2027, 3, 2, 9, 0));
		Event middle = createEvent(
				organization, "Middle event", "Description", "CTF", "0.00",
				LocalDateTime.of(2027, 3, 3, 9, 0));

		jdbcTemplate.update(
				"UPDATE events SET created_at = ? WHERE id = ?",
				Timestamp.valueOf(LocalDateTime.of(2026, 1, 1, 0, 0)),
				oldest.getId());
		jdbcTemplate.update(
				"UPDATE events SET created_at = ? WHERE id = ?",
				Timestamp.valueOf(LocalDateTime.of(2026, 3, 1, 0, 0)),
				newest.getId());
		jdbcTemplate.update(
				"UPDATE events SET created_at = ? WHERE id = ?",
				Timestamp.valueOf(LocalDateTime.of(2026, 2, 1, 0, 0)),
				middle.getId());

		mockMvc.perform(get("/api/events").param("sort", "newest"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(newest.getId()))
				.andExpect(jsonPath("$[1].id").value(middle.getId()))
				.andExpect(jsonPath("$[2].id").value(oldest.getId()));
	}

	@Test
	void publicOrganizationDirectoryListsOnlyApprovedOrganizations() throws Exception {
		Organization approved = createOrganization("Securinets INSAT", ApprovalStatus.APPROVED);
		createOrganization("Pending Club", ApprovalStatus.PENDING);
		createOrganization("Rejected Club", ApprovalStatus.REJECTED);

		MvcResult result = mockMvc.perform(get("/api/organizations"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(approved.getId()))
				.andExpect(jsonPath("$[0].name").value("Securinets INSAT"))
				.andExpect(jsonPath("$[0].description").value("Student organization"))
				.andReturn();
		JsonNode organization = objectMapper.readTree(result.getResponse().getContentAsString()).get(0);

		assertThat(organization.has("owner")).isFalse();
		assertThat(organization.has("ownerEmail")).isFalse();
	}

	@Test
	void publicDetailReturnsApprovedEventAndOrganization() throws Exception {
		Organization organization = createOrganization("Securinets INSAT", ApprovalStatus.APPROVED);
		Event event = createEvent(
				organization, "Student CTF", "Cybersecurity puzzles", "CTF", "0.00",
				LocalDateTime.of(2027, 3, 10, 9, 0));

		mockMvc.perform(get("/api/events/" + event.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(event.getId()))
				.andExpect(jsonPath("$.organization.id").value(organization.getId()))
				.andExpect(jsonPath("$.organization.name").value("Securinets INSAT"));
	}

	@Test
	void unknownAndUnapprovedEventsAreNotFound() throws Exception {
		Organization organization = createOrganization("Pending Club", ApprovalStatus.PENDING);
		Event pendingEvent = createEvent(
				organization, "Pending event", "Not public", "CTF", "0.00",
				LocalDateTime.of(2027, 3, 10, 9, 0));

		mockMvc.perform(get("/api/events/999999"))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/events/" + pendingEvent.getId()))
				.andExpect(status().isNotFound());
	}

	@Test
	void invalidPriceAndSortFiltersAreRejected() throws Exception {
		mockMvc.perform(get("/api/events").param("price", "discounted"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Price filter must be all, free, or paid"));

		mockMvc.perform(get("/api/events").param("sort", "popular"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Sort order must be soonest or newest"));
	}

	@Test
	void openApiDocumentsPublicFiltersAndProtectedCreation() throws Exception {
		MvcResult result = mockMvc.perform(get("/api-docs"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode document = objectMapper.readTree(result.getResponse().getContentAsString());
		JsonNode listOperation = document.path("paths").path("/api/events").path("get");
		List<String> parameterNames = new ArrayList<>();
		listOperation.path("parameters").forEach(parameter ->
				parameterNames.add(parameter.path("name").asText()));

		assertThat(parameterNames).contains("search", "category", "price", "sort");
		assertThat(listOperation.has("security")).isFalse();
		assertThat(document.path("paths").path("/api/events").path("post")
				.path("security").get(0).has("bearerAuth")).isTrue();
		JsonNode itemOperations = document.path("paths").path("/api/events/{id}");
		assertThat(itemOperations.path("put").path("requestBody").isObject()).isTrue();
		assertThat(itemOperations.path("put").path("security").get(0).has("bearerAuth")).isTrue();
		assertThat(itemOperations.path("delete").path("responses").has("204")).isTrue();
		assertThat(itemOperations.path("delete").path("security").get(0).has("bearerAuth")).isTrue();
		JsonNode organizationsOperation = document.path("paths")
				.path("/api/organizations")
				.path("get");
		assertThat(organizationsOperation.path("summary").asText())
				.isEqualTo("List approved organizations");
		assertThat(organizationsOperation.has("security")).isFalse();
		assertThat(organizationsOperation.path("responses").has("200")).isTrue();
	}

	private Organization createOrganization(String name, ApprovalStatus approvalStatus) {
		String email = name.toLowerCase().replace(' ', '.') + "@example.com";
		User owner = userRepository.save(
				new User("Test Organizer", email, "test-password-hash", UserRole.ORGANIZER));
		Organization organization = new Organization(name, "Student organization", owner);
		organization.setApprovalStatus(approvalStatus);
		return organizationRepository.save(organization);
	}

	private Event createEvent(
			Organization organization,
			String title,
			String description,
			String category,
			String price,
			LocalDateTime startDate) {
		return eventRepository.save(new Event(
				title,
				description,
				category,
				null,
				new BigDecimal(price),
				"Tunis",
				startDate.minusDays(1),
				startDate,
				startDate.plusHours(2),
				organization
		));
	}
}
