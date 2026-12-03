package com.estudo.consignado.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * CPF apenas com dígitos (sem pontuação), conforme o contrato da Hiperban.
 */
public record Cpf(String valor) {

	private static final Pattern FORMATO = Pattern.compile("\\d{11}");

	public Cpf {
		Objects.requireNonNull(valor, "cpf é obrigatório");
		if (!FORMATO.matcher(valor).matches()) {
			throw new IllegalArgumentException("CPF deve conter 11 dígitos: " + valor);
		}
	}

	@Override
	public String toString() {
		return valor;
	}
}
