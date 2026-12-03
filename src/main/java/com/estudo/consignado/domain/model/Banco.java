package com.estudo.consignado.domain.model;

import java.util.Objects;

public record Banco(BancoId id, String nome, TipoAutorizacao autorizacao) {

	public Banco {
		Objects.requireNonNull(id, "banco_id é obrigatório");
		Objects.requireNonNull(nome, "nome do banco é obrigatório");
		Objects.requireNonNull(autorizacao, "autorização é obrigatória");
	}
}
