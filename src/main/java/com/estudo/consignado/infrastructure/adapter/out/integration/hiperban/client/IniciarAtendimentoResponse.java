package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Resposta de {@code POST /clt/atendimentos}.
 *
 * <p>A Hiperban responde <strong>HTTP 200 sempre</strong>: sucesso e erro têm o mesmo
 * status, então a decisão é feita por {@code success}. A spec declara o 200 como
 * {@code oneOf} sem discriminador; este record achata os dois formatos possíveis.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record IniciarAtendimentoResponse(
		Boolean success,
		@JsonProperty("atendimento_id") String atendimentoId,
		List<BancoDisponivelPayload> bancos,
		@JsonProperty("error_code") String errorCode,
		String error) {
}
