package com.estudo.consignado.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Credencial inicial usada apenas para semear o banco em desenvolvimento/teste.
 *
 * <p>Em produção o seed não roda ({@code @Profile("!prod")}) e os usuários devem
 * ser provisionados externamente. A senha é gravada somente como hash BCrypt.</p>
 */
@ConfigurationProperties(prefix = "security.usuario")
public record UsuarioProperties(String username, String password, List<String> roles) {

	public UsuarioProperties {
		username = username == null || username.isBlank() ? "12345678901" : username;
		password = password == null || password.isBlank() ? "senha123" : password;
		roles = roles == null || roles.isEmpty() ? List.of("TRABALHADOR") : List.copyOf(roles);
	}
}
