package com.chnowafama.backend.config;

import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.repository.UserRepository;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds an initial ADMIN account only when explicit environment variables
 * ({@code APP_ADMIN_EMAIL} and {@code APP_ADMIN_PASSWORD}) are provided.
 */
@Component
public class AdminBootstrapRunner implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

	private final AdminBootstrapProperties properties;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AdminBootstrapRunner(
			AdminBootstrapProperties properties,
			UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.properties = properties;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		bootstrapIfConfigured();
	}

	@Transactional
	public boolean bootstrapIfConfigured() {
		String rawEmail = properties.getEmail();
		String rawPassword = properties.getPassword();

		boolean hasEmail = rawEmail != null && !rawEmail.isBlank();
		boolean hasPassword = rawPassword != null && !rawPassword.isBlank();

		if (!hasEmail && !hasPassword) {
			return false;
		}
		if (!hasEmail || !hasPassword) {
			log.warn("Admin bootstrap skipped: both APP_ADMIN_EMAIL and APP_ADMIN_PASSWORD must be set.");
			return false;
		}

		String email = rawEmail.trim().toLowerCase(Locale.ROOT);
		if (userRepository.existsByEmailIgnoreCase(email)) {
			return false;
		}

		String fullName = properties.getFullName() != null && !properties.getFullName().isBlank()
				? properties.getFullName().trim()
				: "Platform Administrator";

		userRepository.save(new User(
				fullName,
				email,
				passwordEncoder.encode(rawPassword),
				UserRole.ADMIN
		));
		log.info("Bootstrapped initial ADMIN account for configured email.");
		return true;
	}
}
