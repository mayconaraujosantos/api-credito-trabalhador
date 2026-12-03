package com.estudo.consignado.infrastructure.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Política stateless com JWT (OAuth2 Resource Server).
 *
 * <p>O {@code POST /api/v1/auth/token} é público; documentação e health também.
 * O fluxo de atendimento exige {@code ROLE_TRABALHADOR} e a folha exige
 * {@code ROLE_SISTEMA_FOLHA}. Erros de autenticação/autorização também saem
 * no padrão RFC 9457.</p>
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationConverter jwtAuthenticationConverter)
			throws Exception {
		return http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.POST, "/api/v1/auth/token").permitAll()
						.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/openapi/**").permitAll()
						.requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
						.requestMatchers("/api/v1/atendimentos/**").hasRole("TRABALHADOR")
						.requestMatchers("/api/v1/folha/**").hasRole("SISTEMA_FOLHA")
						.requestMatchers("/api/v1/**").authenticated()
						.anyRequest().authenticated())
				.oauth2ResourceServer(oauth2 -> oauth2
						.authenticationEntryPoint(authenticationEntryPoint())
						.accessDeniedHandler(accessDeniedHandler())
						.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
				.exceptionHandling(handling -> handling
						.authenticationEntryPoint(authenticationEntryPoint())
						.accessDeniedHandler(accessDeniedHandler()))
				.build();
	}

	private static AuthenticationEntryPoint authenticationEntryPoint() {
		return (request, response, ex) -> escreverProblem(
				response, HttpServletResponse.SC_UNAUTHORIZED,
				"Não autorizado", "Token ausente ou inválido.");
	}

	private static AccessDeniedHandler accessDeniedHandler() {
		return (request, response, ex) -> escreverProblem(
				response, HttpServletResponse.SC_FORBIDDEN,
				"Acesso negado", "Permissão insuficiente para este recurso.");
	}

	private static void escreverProblem(HttpServletResponse response, int status, String title, String detail)
			throws IOException {
		response.setStatus(status);
		response.setContentType("application/problem+json");
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.getWriter().write("""
				{"type":"about:blank","title":"%s","status":%d,"detail":"%s"}"""
				.formatted(title, status, detail));
	}
}
