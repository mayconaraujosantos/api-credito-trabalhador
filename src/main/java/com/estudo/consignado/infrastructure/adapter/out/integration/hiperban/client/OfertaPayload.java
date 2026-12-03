package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Oferta do parceiro. Os campos {@code format: double} da spec são desserializados
 * diretamente como {@link BigDecimal}, sem passar por {@code double}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OfertaPayload(
		@JsonProperty("oferta_id") String ofertaId,
		@JsonProperty("valor_liberado") BigDecimal valorLiberado,
		@JsonProperty("valor_parcela") BigDecimal valorParcela,
		@JsonProperty("prazo_meses") Integer prazoMeses,
		@JsonProperty("taxa_juros_mensal") BigDecimal taxaJurosMensal,
		@JsonProperty("cet_anual") BigDecimal cetAnual) {
}
