package com.estudo.consignado.domain.model;

import org.jspecify.annotations.Nullable;

import java.util.Locale;

/**
 * Estado da autorização do cliente em um banco, no polling de ofertas.
 * Status fora do contrato viram {@link #DESCONHECIDO} e não são tratados como terminais.
 */
public enum StatusAutorizacao {

	AGUARDANDO,
	AUTORIZADO,
	RECUSADO,
	EXPIRADO,
	DESCONHECIDO;

	public static StatusAutorizacao from(@Nullable String valor) {
		if (valor == null) {
			return DESCONHECIDO;
		}
		return switch (valor.toLowerCase(Locale.ROOT)) {
			case "aguardando" -> AGUARDANDO;
			case "autorizado" -> AUTORIZADO;
			case "recusado" -> RECUSADO;
			case "expirado" -> EXPIRADO;
			default -> DESCONHECIDO;
		};
	}

	public boolean terminal() {
		return this == AUTORIZADO || this == RECUSADO || this == EXPIRADO;
	}
}
