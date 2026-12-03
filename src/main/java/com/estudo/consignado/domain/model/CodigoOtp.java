package com.estudo.consignado.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Código OTP de 6 dígitos enviado ao cliente durante a autorização bancária.
 */
public record CodigoOtp(String valor) {

	private static final Pattern FORMATO = Pattern.compile("\\d{6}");

	public CodigoOtp {
		Objects.requireNonNull(valor, "código OTP é obrigatório");
		if (!FORMATO.matcher(valor).matches()) {
			throw new IllegalArgumentException("código OTP deve conter 6 dígitos: " + valor);
		}
	}

	@Override
	public String toString() {
		return valor;
	}
}
