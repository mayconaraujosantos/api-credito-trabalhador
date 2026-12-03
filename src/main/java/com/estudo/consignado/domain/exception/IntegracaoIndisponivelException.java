package com.estudo.consignado.domain.exception;

import org.jspecify.annotations.Nullable;

/**
 * Falha técnica ao comunicar com o parceiro (timeout, 5xx, resposta fora do contrato).
 */
public class IntegracaoIndisponivelException extends RuntimeException {

	public IntegracaoIndisponivelException(String mensagem, @Nullable Throwable causa) {
		super(mensagem, causa);
	}
}
