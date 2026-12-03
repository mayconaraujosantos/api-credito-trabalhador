package com.estudo.consignado.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OfertaTest {

	@Test
	@DisplayName("rejeita prazo não positivo")
	void rejeitaPrazoInvalido() {
		assertThatThrownBy(() -> ofertaComPrazo(0))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("prazo");
	}

	@Test
	@DisplayName("rejeita taxa de juros negativa")
	void rejeitaTaxaNegativa() {
		assertThatThrownBy(() -> new Oferta(new OfertaId("ofr_1"), Dinheiro.de("5000"), Dinheiro.de("250"),
				24, new BigDecimal("-1.79"), new BigDecimal("23.45")))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("taxa");
	}

	@Test
	@DisplayName("aceita CET ausente")
	void aceitaCetAusente() {
		new Oferta(new OfertaId("ofr_1"), Dinheiro.de("5000"), Dinheiro.de("250"),
				24, new BigDecimal("1.79"), null);
	}

	@Test
	@DisplayName("rejeita identificador vazio")
	void rejeitaIdentificadorVazio() {
		assertThatThrownBy(() -> new OfertaId(" "))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("oferta_id");
	}

	private Oferta ofertaComPrazo(int prazo) {
		return new Oferta(new OfertaId("ofr_1"), Dinheiro.de("5000"), Dinheiro.de("250"),
				prazo, new BigDecimal("1.79"), new BigDecimal("23.45"));
	}
}
