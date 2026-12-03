package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resposta das operações de autorização/polling de um banco.
 * O contrato usa {@code double}; aqui os valores já entram como {@link BigDecimal}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OfertasBancoResponse(
		Boolean success,
		@JsonProperty("banco_id") String bancoId,
		@JsonProperty("status_autorizacao") String statusAutorizacao,
		List<OfertaPayload> ofertas,
		@JsonProperty("error_code") String errorCode,
		String error) {
}
