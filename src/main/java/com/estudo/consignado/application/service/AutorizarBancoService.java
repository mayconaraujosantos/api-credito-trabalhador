package com.estudo.consignado.application.service;

import com.estudo.consignado.application.port.in.AutorizarBancoUseCase;
import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.CodigoOtp;
import com.estudo.consignado.domain.model.OfertasBanco;

import java.util.Objects;

public class AutorizarBancoService implements AutorizarBancoUseCase {

	private final HiperbanPort hiperbanPort;

	public AutorizarBancoService(HiperbanPort hiperbanPort) {
		this.hiperbanPort = Objects.requireNonNull(hiperbanPort, "hiperbanPort é obrigatório");
	}

	@Override
	public OfertasBanco autorizar(AtendimentoId atendimentoId, BancoId bancoId, CodigoOtp codigo) {
		return hiperbanPort.autorizar(atendimentoId, bancoId, codigo);
	}
}
