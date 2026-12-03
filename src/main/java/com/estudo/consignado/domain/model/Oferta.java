package com.estudo.consignado.domain.model;

import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Oferta liberada por um banco após a autorização do cliente.
 */
public record Oferta(
		OfertaId id,
		Dinheiro valorLiberado,
		Dinheiro valorParcela,
		int prazoMeses,
		BigDecimal taxaJurosMensal,
		@Nullable BigDecimal cetAnual) {

	public Oferta {
		Objects.requireNonNull(id, "oferta_id é obrigatório");
		Objects.requireNonNull(valorLiberado, "valor liberado é obrigatório");
		Objects.requireNonNull(valorParcela, "valor da parcela é obrigatório");
		Objects.requireNonNull(taxaJurosMensal, "taxa de juros mensal é obrigatória");
		if (prazoMeses <= 0) {
			throw new IllegalArgumentException("prazo deve ser positivo: " + prazoMeses);
		}
		if (taxaJurosMensal.signum() < 0) {
			throw new IllegalArgumentException("taxa de juros não pode ser negativa: " + taxaJurosMensal);
		}
		if (cetAnual != null && cetAnual.signum() < 0) {
			throw new IllegalArgumentException("CET não pode ser negativo: " + cetAnual);
		}
	}
}
