package com.estudo.consignado.domain.model;

/**
 * Identificador da oferta no banco parceiro (ex.: {@code ofr_001}).
 */
public record OfertaId(String valor) {

	public OfertaId {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException("oferta_id é obrigatório");
		}
	}
}
