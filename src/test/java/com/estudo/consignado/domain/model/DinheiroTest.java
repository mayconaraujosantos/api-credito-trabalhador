package com.estudo.consignado.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DinheiroTest {

	@Test
	@DisplayName("normaliza para duas casas decimais com arredondamento comercial")
	void normalizaParaDuasCasas() {
		assertThat(new Dinheiro(new BigDecimal("10.005")).valor()).isEqualByComparingTo("10.01");
		assertThat(new Dinheiro(new BigDecimal("10.004")).valor()).isEqualByComparingTo("10.00");
	}

	@Test
	@DisplayName("aceita zero e valores com escala diferente")
	void aceitaZeroEEscalasDiferentes() {
		assertThat(new Dinheiro(BigDecimal.ZERO).valor()).isEqualByComparingTo("0.00");
		assertThat(Dinheiro.de("5000").valor()).isEqualByComparingTo("5000.00");
	}

	@Test
	@DisplayName("igualdade não depende da escala de entrada")
	void igualdadeIgnoraEscala() {
		assertThat(Dinheiro.de("5000")).isEqualTo(Dinheiro.de("5000.00"));
	}

	@Test
	@DisplayName("rejeita valor negativo")
	void rejeitaNegativo() {
		assertThatThrownBy(() -> Dinheiro.de("-0.01"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("negativo");
	}

	@Test
	@DisplayName("rejeita valor nulo")
	void rejeitaNulo() {
		assertThatThrownBy(() -> new Dinheiro(null))
				.isInstanceOf(NullPointerException.class);
	}
}
