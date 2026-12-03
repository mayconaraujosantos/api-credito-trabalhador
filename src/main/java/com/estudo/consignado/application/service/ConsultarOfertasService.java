package com.estudo.consignado.application.service;

import com.estudo.consignado.application.port.in.ConsultarOfertasUseCase;
import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.OfertasBanco;

import java.util.Objects;

public class ConsultarOfertasService implements ConsultarOfertasUseCase {

	private final HiperbanPort hiperbanPort;

	public ConsultarOfertasService(HiperbanPort hiperbanPort) {
		this.hiperbanPort = Objects.requireNonNull(hiperbanPort, "hiperbanPort é obrigatório");
	}

	@Override
	public OfertasBanco consultar(AtendimentoId atendimentoId, BancoId bancoId) {
		return hiperbanPort.consultarBanco(atendimentoId, bancoId);
	}
}
