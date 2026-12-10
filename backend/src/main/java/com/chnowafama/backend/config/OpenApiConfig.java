package com.chnowafama.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures OpenAPI metadata and JWT Bearer security scheme for Swagger UI. */
@Configuration
public class OpenApiConfig {

	public static final String BEARER_AUTH = "bearerAuth";

	@Bean
	public OpenAPI chnowaFamaOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Chnowa Fama? API")
						.version("v1")
						.description("REST API for discovering student events, managing organizations, and reviewing applications."))
				.components(new Components()
						.addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
								.name(BEARER_AUTH)
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")
								.description("Paste the JWT access token returned by /api/auth/login")));
	}
}
