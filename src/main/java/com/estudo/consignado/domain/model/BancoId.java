package com.estudo.consignado.domain.model;

/**
 * Identificador do banco CLT no parceiro (ex.: {@code bmg}).
 */
public record BancoId(String valor) {

	public BancoId {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException("banco_id é obrigatório");
		}
	}
}
