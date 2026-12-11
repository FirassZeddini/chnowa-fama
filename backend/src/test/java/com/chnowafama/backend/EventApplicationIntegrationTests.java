package com.chnowafama.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chnowafama.backend.entity.Application;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.Event;
import com.chnowafama.backend.entity.Organization;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.repository.ApplicationRepository;
import com.chnowafama.backend.repository.EventRepository;
import com.chnowafama.backend.repository.OrganizationRepository;
import com.chnowafama.backend.repository.UserRepository;
import com.chnowafama.backend.security.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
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
import org.springframework.test.web.servlet.MvcResult;

/** Integration tests for student event application submission. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventApplicationIntegrationTests {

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
	private ApplicationRepository applicationRepository;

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
		applicationRepository.deleteAll();
		eventRepository.deleteAll();
		organizationRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void studentCanApplyToAnEventBeforeItsDeadline() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));

		mockMvc.perform(post("/api/events/" + event.getId() + "/applications")
						.header("Authorization", "Bearer " + tokenFor(student)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.studentId").value(student.getId()))
				.andExpect(jsonPath("$.eventId").value(event.getId()))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.submittedAt").isNotEmpty());

		Application saved = applicationRepository.findAll().get(0);
		assertThat(saved.getStudent().getId()).isEqualTo(student.getId());
		assertThat(saved.getEvent().getId()).isEqualTo(event.getId());
		assertThat(saved.getStatus().name()).isEqualTo("PENDING");
	}

	@Test
	void studentCannotApplyToTheSameEventTwice() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));
		String token = tokenFor(student);

		mockMvc.perform(post("/api/events/" + event.getId() + "/applications")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/events/" + event.getId() + "/applications")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("You have already applied to this event"));

		assertThat(applicationRepository.count()).isEqualTo(1);
	}

	@Test
	void studentCanReapplyAfterWithdrawingTheirApplication() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));
		String token = tokenFor(student);

		MvcResult firstSubmission = mockMvc.perform(post("/api/events/" + event.getId() + "/applications")
					.header("Authorization", "Bearer " + token))
				.andExpect(status().isCreated())
				.andReturn();
		JsonNode originalApplication = objectMapper.readTree(
				firstSubmission.getResponse().getContentAsString());
		long applicationId = originalApplication.path("id").asLong();
		String originalSubmittedAt = originalApplication.path("submittedAt").asText();

		mockMvc.perform(patch("/api/applications/" + applicationId + "/withdraw")
					.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("WITHDRAWN"));

		MvcResult reapplicationResult = mockMvc.perform(
				post("/api/events/" + event.getId() + "/applications")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(applicationId))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andReturn();
		JsonNode reapplication = objectMapper.readTree(
				reapplicationResult.getResponse().getContentAsString());
		assertThat(LocalDateTime.parse(reapplication.path("submittedAt").asText()))
				.isAfter(LocalDateTime.parse(originalSubmittedAt));

		assertThat(applicationRepository.count()).isEqualTo(1);
		assertThat(applicationRepository.findById(applicationId).orElseThrow().getStatus().name())
				.isEqualTo("PENDING");
	}

	@Test
	void studentCannotApplyAfterTheDeadline() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().minusDays(1));

		mockMvc.perform(post("/api/events/" + event.getId() + "/applications")
						.header("Authorization", "Bearer " + tokenFor(student)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("The application deadline has passed"));

		assertThat(applicationRepository.count()).isZero();
	}

	@Test
	void applicationForMissingEventReturnsNotFound() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);

		mockMvc.perform(post("/api/events/999999/applications")
						.header("Authorization", "Bearer " + tokenFor(student)))
				.andExpect(status().isNotFound());

		assertThat(applicationRepository.count()).isZero();
	}

	@Test
	void signedOutUserCannotApply() throws Exception {
		Event event = createEvent(LocalDateTime.now().plusDays(1));

		mockMvc.perform(post("/api/events/" + event.getId() + "/applications")
						.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isUnauthorized());

		assertThat(applicationRepository.count()).isZero();
	}

	@Test
	void organizerCannotApplyAsAStudent() throws Exception {
		User organizer = createUser("organizer@example.com", UserRole.ORGANIZER);
		Event event = createEvent(LocalDateTime.now().plusDays(1));

		mockMvc.perform(post("/api/events/" + event.getId() + "/applications")
						.header("Authorization", "Bearer " + tokenFor(organizer)))
				.andExpect(status().isForbidden());

		assertThat(applicationRepository.count()).isZero();
	}

	@Test
	void studentCanListOnlyTheirOwnApplications() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);
		User anotherStudent = createUser("another-student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));
		Application ownApplication = applicationRepository.save(new Application(student, event));
		applicationRepository.save(new Application(anotherStudent, event));

		mockMvc.perform(get("/api/applications/me")
						.header("Authorization", "Bearer " + tokenFor(student)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(ownApplication.getId()))
				.andExpect(jsonPath("$[0].studentId").value(student.getId()));
	}

	@Test
	void studentCanWithdrawTheirPendingApplicationWithoutDeletingIt() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));
		Application application = applicationRepository.save(new Application(student, event));

		mockMvc.perform(patch("/api/applications/" + application.getId() + "/withdraw")
						.header("Authorization", "Bearer " + tokenFor(student)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(application.getId()))
				.andExpect(jsonPath("$.status").value("WITHDRAWN"));

		assertThat(applicationRepository.findById(application.getId())).isPresent();
		assertThat(applicationRepository.findById(application.getId()).orElseThrow().getStatus().name())
				.isEqualTo("WITHDRAWN");
	}

	@Test
	void studentCannotWithdrawAnotherStudentsApplication() throws Exception {
		User owner = createUser("owner@example.com", UserRole.STUDENT);
		User anotherStudent = createUser("another-student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));
		Application application = applicationRepository.save(new Application(owner, event));

		mockMvc.perform(patch("/api/applications/" + application.getId() + "/withdraw")
						.header("Authorization", "Bearer " + tokenFor(anotherStudent)))
				.andExpect(status().isNotFound());

		assertThat(applicationRepository.findById(application.getId()).orElseThrow().getStatus().name())
				.isEqualTo("PENDING");
	}

	@Test
	void organizerCannotViewOrWithdrawStudentApplications() throws Exception {
		User organizer = createUser("organizer@example.com", UserRole.ORGANIZER);
		User student = createUser("student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));
		Application application = applicationRepository.save(new Application(student, event));
		String token = tokenFor(organizer);

		mockMvc.perform(get("/api/applications/me")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());

		mockMvc.perform(patch("/api/applications/" + application.getId() + "/withdraw")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());
	}

	@Test
	void signedOutUserCannotViewOrWithdrawApplications() throws Exception {
		mockMvc.perform(get("/api/applications/me"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(patch("/api/applications/1/withdraw"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void studentCannotWithdrawAnApplicationThatIsNotPending() throws Exception {
		User student = createUser("student@example.com", UserRole.STUDENT);
		Event event = createEvent(LocalDateTime.now().plusDays(1));
		Application application = new Application(student, event);
		application.setStatus(com.chnowafama.backend.entity.ApplicationStatus.ACCEPTED);
		application = applicationRepository.save(application);

		mockMvc.perform(patch("/api/applications/" + application.getId() + "/withdraw")
						.header("Authorization", "Bearer " + tokenFor(student)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Only pending applications can be withdrawn"));

		assertThat(applicationRepository.findById(application.getId()).orElseThrow().getStatus().name())
				.isEqualTo("ACCEPTED");
	}

	@Test
	void openApiDocumentsStudentApplicationEndpoint() throws Exception {
		MvcResult result = mockMvc.perform(get("/api-docs"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode document = objectMapper.readTree(result.getResponse().getContentAsString());
		JsonNode operation = document.path("paths")
				.path("/api/events/{eventId}/applications")
				.path("post");

		assertThat(operation.path("summary").asText()).isEqualTo("Apply to an event");
		assertThat(operation.path("security").get(0).has("bearerAuth")).isTrue();
		assertThat(operation.path("responses").has("201")).isTrue();
		assertThat(operation.path("parameters").get(0).path("name").asText()).isEqualTo("eventId");

		assertOpenApiOperation("/api/applications/me", "get", "List my applications", "200");
		assertOpenApiOperation(
				"/api/applications/{applicationId}/withdraw",
				"patch",
				"Withdraw my pending application",
				"200");
	}

	private void assertOpenApiOperation(
			String path, String method, String summary, String successStatus) throws Exception {
		MvcResult result = mockMvc.perform(get("/api-docs"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode document = objectMapper.readTree(result.getResponse().getContentAsString());
		JsonNode operation = document.path("paths").path(path).path(method);

		assertThat(operation.path("summary").asText()).isEqualTo(summary);
		assertThat(operation.path("security").get(0).has("bearerAuth")).isTrue();
		assertThat(operation.path("responses").has(successStatus)).isTrue();
	}

	private Event createEvent(LocalDateTime applicationDeadline) {
		User organizer = createUser("event-organizer@example.com", UserRole.ORGANIZER);
		Organization organization = new Organization(
				"Approved Organization", "Organization for application tests", organizer);
		organization.setApprovalStatus(ApprovalStatus.APPROVED);
		Organization savedOrganization = organizationRepository.save(organization);
		LocalDateTime startDate = LocalDateTime.now().plusDays(7);
		return eventRepository.save(new Event(
				"Student CTF",
				"A cybersecurity event for students",
				"CTF",
				null,
				BigDecimal.ZERO,
				"Tunis",
				applicationDeadline,
				startDate,
				startDate.plusHours(2),
				savedOrganization
		));
	}

	private User createUser(String email, UserRole role) {
		return userRepository.save(new User("Test User", email, "test-password-hash", role));
	}

	private String tokenFor(User user) {
		return jwtService.generateToken(user);
	}
}
