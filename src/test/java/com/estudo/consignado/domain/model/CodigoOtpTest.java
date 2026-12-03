package com.estudo.consignado.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CodigoOtpTest {

	@Test
	@DisplayName("aceita código com exatamente 6 dígitos")
	void aceitaCodigoValido() {
		assertThat(new CodigoOtp("123456").valor()).isEqualTo("123456");
	}

	@Test
	@DisplayName("rejeita código com tamanho diferente de 6")
	void rejeitaTamanhoInvalido() {
		assertThatThrownBy(() -> new CodigoOtp("12345"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("6 dígitos");
		assertThatThrownBy(() -> new CodigoOtp("1234567"))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("rejeita caracteres não numéricos")
	void rejeitaCaracteresNaoNumericos() {
		assertThatThrownBy(() -> new CodigoOtp("12a456"))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("rejeita código nulo")
	void rejeitaNulo() {
		assertThatThrownBy(() -> new CodigoOtp(null))
				.isInstanceOf(NullPointerException.class);
	}
}
