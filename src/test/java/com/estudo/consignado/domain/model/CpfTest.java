package com.estudo.consignado.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CpfTest {

	@Test
	@DisplayName("aceita CPF com exatamente 11 dígitos")
	void aceitaCpfValido() {
		assertThat(new Cpf("12345678901").valor()).isEqualTo("12345678901");
	}

	@Test
	@DisplayName("rejeita CPF formatado (pontuação)")
	void rejeitaCpfFormatado() {
		assertThatThrownBy(() -> new Cpf("123.456.789-01"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("11 dígitos");
	}

	@Test
	@DisplayName("rejeita CPF com quantidade de dígitos diferente de 11")
	void rejeitaTamanhoInvalido() {
		assertThatThrownBy(() -> new Cpf("1234567890"))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("rejeita CPF com caracteres não numéricos")
	void rejeitaCaracteresNaoNumericos() {
		assertThatThrownBy(() -> new Cpf("1234567890a"))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("rejeita CPF nulo")
	void rejeitaNulo() {
		assertThatThrownBy(() -> new Cpf(null))
				.isInstanceOf(NullPointerException.class);
	}
}
