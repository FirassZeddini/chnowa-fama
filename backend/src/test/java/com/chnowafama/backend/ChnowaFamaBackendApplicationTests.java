package com.chnowafama.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Starter integration tests verifying Spring Boot context, Flyway, health, and Swagger routes. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChnowaFamaBackendApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void healthEndpointReturnsUp() throws Exception {
		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(jsonPath("$.service").value("chnowa-fama-backend"));
	}

	@Test
	void openApiDocsAreServedAtConfiguredPath() throws Exception {
		mockMvc.perform(get("/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Chnowa Fama? API"))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/api/health")));
	}

	@Test
	void swaggerUiIsReachableAtConfiguredPath() throws Exception {
		mockMvc.perform(get("/swagger"))
				.andExpect(status().is3xxRedirection());
	}
}
