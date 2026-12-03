package com.estudo.consignado.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Locale;

/**
 * Mecanismo de autorização do cliente por banco. O contrato prevê tipos futuros:
 * valores desconhecidos viram {@link Desconhecido} em vez de quebrar o fluxo.
 */
public sealed interface TipoAutorizacao
		permits TipoAutorizacao.Otp, TipoAutorizacao.Link, TipoAutorizacao.WhatsApp,
		TipoAutorizacao.Nenhuma, TipoAutorizacao.Desconhecido {

	/** Texto orientando o cliente sobre como autorizar, comum a todos os tipos. */
	String instrucao();

	record Otp(String instrucao, boolean reenvioPermitido, @Nullable Instant expiraEm) implements TipoAutorizacao {
	}

	record Link(String instrucao, @Nullable String url) implements TipoAutorizacao {
	}

	record WhatsApp(String instrucao, @Nullable String referencia) implements TipoAutorizacao {
	}

	record Nenhuma(String instrucao) implements TipoAutorizacao {
	}

	record Desconhecido(@Nullable String tipoOriginal, String instrucao) implements TipoAutorizacao {
	}

	static TipoAutorizacao from(@Nullable String tipo, @Nullable String instrucao, @Nullable String url,
			@Nullable String referencia, @Nullable Boolean reenvioPermitido, @Nullable Instant expiraEm) {
		String texto = instrucao == null ? "" : instrucao;
		if (tipo == null) {
			return new Desconhecido(null, texto);
		}
		return switch (tipo.toLowerCase(Locale.ROOT)) {
			case "otp" -> new Otp(texto, Boolean.TRUE.equals(reenvioPermitido), expiraEm);
			case "link" -> new Link(texto, url);
			case "whatsapp" -> new WhatsApp(texto, referencia);
			case "nenhuma" -> new Nenhuma(texto);
			default -> new Desconhecido(tipo, texto);
		};
	}
}
