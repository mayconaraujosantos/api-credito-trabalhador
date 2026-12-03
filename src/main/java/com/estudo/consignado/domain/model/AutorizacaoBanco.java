package com.estudo.consignado.domain.model;

import java.util.Objects;

/**
 * Resultado de disparar a autorização de um banco (ex.: link, OTP ou WhatsApp).
 */
public record AutorizacaoBanco(BancoId bancoId, TipoAutorizacao autorizacao) {

	public AutorizacaoBanco {
		Objects.requireNonNull(bancoId, "banco_id é obrigatório");
		Objects.requireNonNull(autorizacao, "autorização é obrigatória");
	}
}
