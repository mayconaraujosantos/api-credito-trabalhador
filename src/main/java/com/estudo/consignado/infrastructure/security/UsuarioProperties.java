package com.estudo.consignado.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Credencial de demonstração usada enquanto não existe a slice de usuários.
 * Em produção, substituir por um {@code UserDetailsService} persistente.
 */
@ConfigurationProperties(prefix = "security.usuario")
public record UsuarioProperties(String username, String password, List<String> roles) {

	public UsuarioProperties {
		username = username == null || username.isBlank() ? "12345678901" : username;
		password = password == null || password.isBlank() ? "senha123" : password;
		roles = roles == null || roles.isEmpty() ? List.of("TRABALHADOR") : List.copyOf(roles);
	}
}
