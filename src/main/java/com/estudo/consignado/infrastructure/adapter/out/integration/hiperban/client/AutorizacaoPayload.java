package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Autorização polimórfica por banco. {@code tipo} é o discriminador; campos como
 * {@code url}, {@code referencia} e {@code expira_em} aparecem conforme o tipo.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AutorizacaoPayload(
		Boolean necessaria,
		String tipo,
		String instrucao,
		String url,
		String referencia,
		@JsonProperty("reenvio_permitido") Boolean reenvioPermitido,
		@JsonProperty("expira_em") Instant expiraEm) {
}
