package com.estudo.consignado.domain.exception;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * O parceiro respondeu com sucesso HTTP mas recusou a operação (success=false).
 */
public class IntegracaoRecusadaException extends RuntimeException {

	private final String codigo;

	public IntegracaoRecusadaException(String codigo, @Nullable String detalhe) {
		super(montarMensagem(codigo, detalhe));
		this.codigo = Objects.requireNonNull(codigo, "código do erro é obrigatório");
	}

	public String codigo() {
		return codigo;
	}

	private static String montarMensagem(String codigo, @Nullable String detalhe) {
		return detalhe == null || detalhe.isBlank() ? codigo : codigo + ": " + detalhe;
	}
}
