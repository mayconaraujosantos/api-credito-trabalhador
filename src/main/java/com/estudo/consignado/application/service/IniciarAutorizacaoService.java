package com.estudo.consignado.application.service;

import com.estudo.consignado.application.port.in.IniciarAutorizacaoUseCase;
import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;

import java.util.Objects;

public class IniciarAutorizacaoService implements IniciarAutorizacaoUseCase {

	private final HiperbanPort hiperbanPort;

	public IniciarAutorizacaoService(HiperbanPort hiperbanPort) {
		this.hiperbanPort = Objects.requireNonNull(hiperbanPort, "hiperbanPort é obrigatório");
	}

	@Override
	public AutorizacaoBanco iniciar(AtendimentoId atendimentoId, BancoId bancoId) {
		return hiperbanPort.iniciarAutorizacao(atendimentoId, bancoId);
	}
}
