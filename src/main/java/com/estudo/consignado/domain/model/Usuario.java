package com.estudo.consignado.domain.model;

import java.util.Set;

/**
 * Usuário autenticável da API, independente do mecanismo de autenticação.
 *
 * <p>A senha é armazenada apenas como hash (BCrypt); o domínio nunca vê a senha
 * em texto puro. As roles são nomes simples (ex.: {@code TRABALHADOR}); o prefixo
 * {@code ROLE_} é responsabilidade do adapter de segurança.</p>
 */
public record Usuario(String username, String senhaHash, Set<String> roles, boolean ativo) {

	public Usuario {
		if (username == null || username.isBlank()) {
			throw new IllegalArgumentException("username é obrigatório");
		}
		if (senhaHash == null || senhaHash.isBlank()) {
			throw new IllegalArgumentException("senhaHash é obrigatório");
		}
		roles = roles == null || roles.isEmpty() ? Set.of() : Set.copyOf(roles);
	}
}
