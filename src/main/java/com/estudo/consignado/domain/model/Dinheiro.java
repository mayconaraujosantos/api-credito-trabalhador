package com.estudo.consignado.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Valor monetário em reais, normalizado em duas casas (arredondamento comercial).
 * Base para nunca trafegar {@code double} nas regras de negócio.
 */
public record Dinheiro(BigDecimal valor) {

	private static final int ESCALA = 2;

	public Dinheiro {
		Objects.requireNonNull(valor, "valor é obrigatório");
		if (valor.signum() < 0) {
			throw new IllegalArgumentException("valor não pode ser negativo: " + valor);
		}
		valor = valor.setScale(ESCALA, RoundingMode.HALF_UP);
	}

	public static Dinheiro de(String valor) {
		Objects.requireNonNull(valor, "valor é obrigatório");
		return new Dinheiro(new BigDecimal(valor));
	}

	@Override
	public String toString() {
		return valor.toPlainString();
	}
}
