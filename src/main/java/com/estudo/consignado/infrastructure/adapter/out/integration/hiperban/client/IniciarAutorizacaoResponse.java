package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Resposta de {@code POST .../bancos/{banco_id}/iniciar-autorizacao}.
 * HTTP 200 sempre; sucesso e erro são distinguidos por {@code success}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record IniciarAutorizacaoResponse(
		Boolean success,
		@JsonProperty("banco_id") String bancoId,
		AutorizacaoPayload autorizacao,
		@JsonProperty("error_code") String errorCode,
		String error) {
}
