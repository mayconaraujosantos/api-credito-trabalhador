package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Banco CLT disponível para o cliente, com o mecanismo de autorização exigido.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BancoDisponivelPayload(
		@JsonProperty("banco_id") String bancoId,
		String nome,
		AutorizacaoPayload autorizacao) {
}
