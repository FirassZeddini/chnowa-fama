package com.chnowafama.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Binds optional explicit environment variables for seeding an initial ADMIN account. */
@Component
@ConfigurationProperties(prefix = "app.admin")
public class AdminBootstrapProperties {

	private String email = "";
	private String password = "";
	private String fullName = "Platform Administrator";

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
}
