package com.estudo.consignado.domain.model;

import java.util.List;
import java.util.Objects;

public record Atendimento(AtendimentoId id, List<Banco> bancos) {

	public Atendimento {
		Objects.requireNonNull(id, "atendimento_id é obrigatório");
		Objects.requireNonNull(bancos, "bancos é obrigatório");
		bancos = List.copyOf(bancos);
	}
}
