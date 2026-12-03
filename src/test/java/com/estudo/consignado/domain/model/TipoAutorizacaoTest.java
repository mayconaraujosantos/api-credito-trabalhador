package com.estudo.consignado.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class TipoAutorizacaoTest {

	@Test
	@DisplayName("mapeia otp com reenvio e expiração")
	void mapeiaOtp() {
		Instant expiraEm = Instant.parse("2026-09-20T18:30:00Z");

		TipoAutorizacao tipo = TipoAutorizacao.from("otp", "SMS", null, null, true, expiraEm);

		assertThat(tipo).isEqualTo(new TipoAutorizacao.Otp("SMS", true, expiraEm));
	}

	@Test
	@DisplayName("mapeia link com url")
	void mapeiaLink() {
		TipoAutorizacao tipo = TipoAutorizacao.from("link", "Envie o link", "https://autoriza/x", null, null, null);

		assertThat(tipo).isEqualTo(new TipoAutorizacao.Link("Envie o link", "https://autoriza/x"));
	}

	@Test
	@DisplayName("mapeia whatsapp com referência")
	void mapeiaWhatsapp() {
		TipoAutorizacao tipo = TipoAutorizacao.from("whatsapp", "Zap", null, "ref-1", null, null);

		assertThat(tipo).isEqualTo(new TipoAutorizacao.WhatsApp("Zap", "ref-1"));
	}

	@Test
	@DisplayName("mapeia nenhuma")
	void mapeiaNenhuma() {
		assertThat(TipoAutorizacao.from("nenhuma", "Sem autorização", null, null, null, null))
				.isInstanceOf(TipoAutorizacao.Nenhuma.class);
	}

	@Test
	@DisplayName("banco novo com tipo inédito não quebra: vira Desconhecido")
	void mapeiaTipoDesconhecido() {
		TipoAutorizacao tipo = TipoAutorizacao.from("biometria", "Compareça à agência", null, null, null, null);

		assertThat(tipo).isInstanceOf(TipoAutorizacao.Desconhecido.class);
		assertThat(((TipoAutorizacao.Desconhecido) tipo).tipoOriginal()).isEqualTo("biometria");
	}

	@Test
	@DisplayName("tipo ausente vira Desconhecido")
	void mapeiaTipoAusente() {
		assertThat(TipoAutorizacao.from(null, null, null, null, null, null))
				.isInstanceOf(TipoAutorizacao.Desconhecido.class);
	}

	@Test
	@DisplayName("é tolerante a maiúsculas")
	void toleraMaiusculas() {
		assertThat(TipoAutorizacao.from("OTP", "SMS", null, null, false, null))
				.isInstanceOf(TipoAutorizacao.Otp.class);
	}
}
