package com.chnowafama.backend;

import static org.assertj.core.api.Assertions.assertThat;

import com.chnowafama.backend.config.AdminBootstrapProperties;
import com.chnowafama.backend.config.AdminBootstrapRunner;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.repository.OrganizationRepository;
import com.chnowafama.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

/** Verifies admin bootstrap only runs when explicit credentials are configured. */
@SpringBootTest
@ActiveProfiles("test")
class AdminBootstrapRunnerTests {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private OrganizationRepository organizationRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void cleanDatabase() {
		organizationRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void doesNotCreateAdminWhenEnvPropertiesAreBlank() {
		AdminBootstrapProperties props = new AdminBootstrapProperties();
		AdminBootstrapRunner runner = new AdminBootstrapRunner(props, userRepository, passwordEncoder);

		boolean created = runner.bootstrapIfConfigured();

		assertThat(created).isFalse();
		assertThat(userRepository.count()).isZero();
	}

	@Test
	void createsAdminIdempotentlyWhenExplicitPropertiesAreSet() {
		AdminBootstrapProperties props = new AdminBootstrapProperties();
		props.setEmail("BootstrapAdmin@Example.com");
		props.setPassword("ExplicitEnvPass123!");
		props.setFullName("Lead Admin");
		AdminBootstrapRunner runner = new AdminBootstrapRunner(props, userRepository, passwordEncoder);

		boolean firstRun = runner.bootstrapIfConfigured();
		boolean secondRun = runner.bootstrapIfConfigured();

		assertThat(firstRun).isTrue();
		assertThat(secondRun).isFalse();
		assertThat(userRepository.count()).isEqualTo(1);

		User admin = userRepository.findByEmailIgnoreCase("bootstrapadmin@example.com").orElseThrow();
		assertThat(admin.getRole()).isEqualTo(UserRole.ADMIN);
		assertThat(admin.getFullName()).isEqualTo("Lead Admin");
		assertThat(passwordEncoder.matches("ExplicitEnvPass123!", admin.getPasswordHash())).isTrue();
	}
}
