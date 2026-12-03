package com.estudo.consignado.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatusAutorizacaoTest {

	@Test
	@DisplayName("mapeia os quatro status do contrato")
	void mapeiaStatusDoContrato() {
		assertThat(StatusAutorizacao.from("aguardando")).isEqualTo(StatusAutorizacao.AGUARDANDO);
		assertThat(StatusAutorizacao.from("autorizado")).isEqualTo(StatusAutorizacao.AUTORIZADO);
		assertThat(StatusAutorizacao.from("recusado")).isEqualTo(StatusAutorizacao.RECUSADO);
		assertThat(StatusAutorizacao.from("expirado")).isEqualTo(StatusAutorizacao.EXPIRADO);
	}

	@Test
	@DisplayName("tolera maiúsculas")
	void toleraMaiusculas() {
		assertThat(StatusAutorizacao.from("AUTORIZADO")).isEqualTo(StatusAutorizacao.AUTORIZADO);
	}

	@Test
	@DisplayName("status desconhecido ou ausente não vira autorizado")
	void statusDesconhecido() {
		assertThat(StatusAutorizacao.from("em_analise_manual")).isEqualTo(StatusAutorizacao.DESCONHECIDO);
		assertThat(StatusAutorizacao.from(null)).isEqualTo(StatusAutorizacao.DESCONHECIDO);
	}

	@Test
	@DisplayName("só autorizado, recusado e expirado são terminais")
	void somenteStatusFinaisSaoTerminais() {
		assertThat(StatusAutorizacao.AUTORIZADO.terminal()).isTrue();
		assertThat(StatusAutorizacao.RECUSADO.terminal()).isTrue();
		assertThat(StatusAutorizacao.EXPIRADO.terminal()).isTrue();
		assertThat(StatusAutorizacao.AGUARDANDO.terminal()).isFalse();
		assertThat(StatusAutorizacao.DESCONHECIDO.terminal()).isFalse();
	}
}
