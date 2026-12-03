package com.estudo.consignado.domain.model;

import java.util.List;
import java.util.Objects;

/**
 * Estado de autorização/ofertas de um banco — resposta do polling.
 */
public record OfertasBanco(BancoId bancoId, StatusAutorizacao status, List<Oferta> ofertas) {

	public OfertasBanco {
		Objects.requireNonNull(bancoId, "banco_id é obrigatório");
		Objects.requireNonNull(status, "status da autorização é obrigatório");
		Objects.requireNonNull(ofertas, "ofertas é obrigatório");
		ofertas = List.copyOf(ofertas);
	}
}
