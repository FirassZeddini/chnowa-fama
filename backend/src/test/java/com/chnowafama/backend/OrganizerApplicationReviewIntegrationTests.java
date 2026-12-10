package com.chnowafama.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.chnowafama.backend.entity.Application;
import com.chnowafama.backend.entity.ApplicationStatus;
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

/** Integration tests for organization-owned application review. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrganizerApplicationReviewIntegrationTests {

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

	@Test
	void organizerCanListOnlyApplicationsForTheirOwnEvents() throws Exception {
		Organization organization = createOrganization("owner@example.com");
		Organization otherOrganization = createOrganization("other-owner@example.com");
		Event event = createEvent(organization, "Owned CTF");
		Event otherEvent = createEvent(otherOrganization, "Other CTF");
		Application application = createApplication(createStudent("student@example.com"), event);
		createApplication(createStudent("other-student@example.com"), otherEvent);

		mockMvc.perform(get("/api/organizer/applications")
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(application.getId()))
				.andExpect(jsonPath("$[0].studentName").value("Test Student"))
				.andExpect(jsonPath("$[0].studentEmail").value("student@example.com"))
				.andExpect(jsonPath("$[0].eventTitle").value("Owned CTF"))
				.andExpect(jsonPath("$[0].status").value("PENDING"));
	}

	@Test
	void organizerCanAcceptAndRejectPendingApplications() throws Exception {
		Organization organization = createOrganization("owner@example.com");
		Event event = createEvent(organization, "Owned CTF");
		Application acceptedApplication = createApplication(
				createStudent("accepted@example.com"), event);
		Application rejectedApplication = createApplication(
				createStudent("rejected@example.com"), event);
		String token = tokenFor(organization.getOwner());

		mockMvc.perform(patch("/api/organizer/applications/"
						+ acceptedApplication.getId() + "/decision")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"decision\":\"ACCEPTED\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ACCEPTED"));

		mockMvc.perform(patch("/api/organizer/applications/"
						+ rejectedApplication.getId() + "/decision")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"decision\":\"REJECTED\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REJECTED"));

		assertThat(applicationRepository.findById(acceptedApplication.getId()).orElseThrow().getStatus())
				.isEqualTo(ApplicationStatus.ACCEPTED);
		assertThat(applicationRepository.findById(rejectedApplication.getId()).orElseThrow().getStatus())
				.isEqualTo(ApplicationStatus.REJECTED);
	}

	@Test
	void organizerCannotReviewAnApplicationOwnedByAnotherOrganization() throws Exception {
		Organization organization = createOrganization("owner@example.com");
		Organization otherOrganization = createOrganization("other-owner@example.com");
		Application otherApplication = createApplication(
				createStudent("student@example.com"),
				createEvent(otherOrganization, "Other CTF"));

		mockMvc.perform(patch("/api/organizer/applications/"
						+ otherApplication.getId() + "/decision")
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"decision\":\"ACCEPTED\"}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Application not found"));

		assertThat(applicationRepository.findById(otherApplication.getId()).orElseThrow().getStatus())
				.isEqualTo(ApplicationStatus.PENDING);
	}

	@Test
	void organizerCannotReviewAnApplicationThatIsNoLongerPending() throws Exception {
		Organization organization = createOrganization("owner@example.com");
		Application application = createApplication(
				createStudent("student@example.com"),
				createEvent(organization, "Owned CTF"));
		application.setStatus(ApplicationStatus.ACCEPTED);
		applicationRepository.save(application);

		mockMvc.perform(patch("/api/organizer/applications/"
						+ application.getId() + "/decision")
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"decision\":\"REJECTED\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Only pending applications can be reviewed"));
	}

	@Test
	void reviewEndpointsRequireAnApprovedOrganizer() throws Exception {
		User student = createStudent("student@example.com");

		mockMvc.perform(get("/api/organizer/applications")
						.header("Authorization", "Bearer " + tokenFor(student)))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/organizer/applications"))
				.andExpect(status().isUnauthorized());

		Organization pendingOrganization = createOrganization("pending-owner@example.com");
		pendingOrganization.setApprovalStatus(ApprovalStatus.PENDING);
		organizationRepository.save(pendingOrganization);

		mockMvc.perform(get("/api/organizer/applications")
						.header("Authorization", "Bearer " + tokenFor(pendingOrganization.getOwner())))
				.andExpect(status().isForbidden());
	}

	@Test
	void reviewDecisionMustBeAcceptOrReject() throws Exception {
		Organization organization = createOrganization("owner@example.com");
		Application application = createApplication(
				createStudent("student@example.com"),
				createEvent(organization, "Owned CTF"));

		mockMvc.perform(patch("/api/organizer/applications/"
						+ application.getId() + "/decision")
						.header("Authorization", "Bearer " + tokenFor(organization.getOwner()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"decision\":\"PENDING\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void organizerApplicationEndpointsAreDocumentedAsAuthenticated() throws Exception {
		MvcResult result = mockMvc.perform(get("/api-docs"))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode document = objectMapper.readTree(result.getResponse().getContentAsString());
		JsonNode listOperation = document.path("paths")
				.path("/api/organizer/applications")
				.path("get");
		JsonNode decisionOperation = document.path("paths")
				.path("/api/organizer/applications/{applicationId}/decision")
				.path("patch");

		assertThat(listOperation.path("summary").asText())
				.isEqualTo("List applications for my organization's events");
		assertThat(listOperation.path("security").get(0).has("bearerAuth")).isTrue();
		assertThat(decisionOperation.path("summary").asText())
				.isEqualTo("Accept or reject a pending application");
		assertThat(decisionOperation.path("security").get(0).has("bearerAuth")).isTrue();
		assertThat(decisionOperation.path("requestBody").isMissingNode()).isFalse();
	}

	private void cleanDatabase() {
		applicationRepository.deleteAll();
		eventRepository.deleteAll();
		organizationRepository.deleteAll();
		userRepository.deleteAll();
	}

	private Organization createOrganization(String ownerEmail) {
		User owner = userRepository.save(new User(
				"Test Organizer", ownerEmail, "test-password-hash", UserRole.ORGANIZER));
		Organization organization = new Organization(
				"Organization " + ownerEmail,
				"Organization for application review tests",
				owner);
		organization.setApprovalStatus(ApprovalStatus.APPROVED);
		return organizationRepository.save(organization);
	}

	private User createStudent(String email) {
		return userRepository.save(new User("Test Student", email, "test-password-hash", UserRole.STUDENT));
	}

	private Event createEvent(Organization organization, String title) {
		LocalDateTime startDate = LocalDateTime.now().plusDays(7);
		return eventRepository.save(new Event(
				title,
				"A cybersecurity event for students",
				"CTF",
				null,
				BigDecimal.ZERO,
				"Tunis",
				LocalDateTime.now().plusDays(1),
				startDate,
				startDate.plusHours(2),
				organization
		));
	}

	private Application createApplication(User student, Event event) {
		return applicationRepository.save(new Application(student, event));
	}

	private String tokenFor(User user) {
		return jwtService.generateToken(user);
	}
}
