package com.estudo.consignado.domain.model;

/**
 * Identificador do atendimento no parceiro (ex.: {@code atd_xyz}). IDs são strings por contrato.
 */
public record AtendimentoId(String valor) {

	public AtendimentoId {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException("atendimento_id é obrigatório");
		}
	}
}
