package com.estudo.consignado.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioTest {

	@Test
	@DisplayName("normaliza roles nulas ou vazias para conjunto vazio")
	void normalizaRoles() {
		assertThat(new Usuario("12345678901", "hash", null, true).roles()).isEmpty();
		assertThat(new Usuario("12345678901", "hash", Set.of(), true).roles()).isEmpty();
	}

	@Test
	@DisplayName("preserva as roles informadas")
	void preservaRoles() {
		var usuario = new Usuario("12345678901", "hash", Set.of("TRABALHADOR", "ANALISTA"), true);

		assertThat(usuario.roles()).containsExactlyInAnyOrder("TRABALHADOR", "ANALISTA");
	}

	@Test
	@DisplayName("exige username e senha")
	void exigeCamposObrigatorios() {
		assertThatThrownBy(() -> new Usuario(" ", "hash", Set.of(), true))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("username");
		assertThatThrownBy(() -> new Usuario("12345678901", null, Set.of(), true))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("senhaHash");
	}
}
