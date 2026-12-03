package com.estudo.consignado.application.service;

import com.estudo.consignado.application.port.in.IniciarAtendimentoUseCase;
import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.DadosCliente;

import java.util.Objects;

public class IniciarAtendimentoService implements IniciarAtendimentoUseCase {

	private final HiperbanPort hiperbanPort;

	public IniciarAtendimentoService(HiperbanPort hiperbanPort) {
		this.hiperbanPort = Objects.requireNonNull(hiperbanPort, "hiperbanPort é obrigatório");
	}

	@Override
	public Atendimento executar(DadosCliente cliente) {
		return hiperbanPort.iniciarAtendimento(cliente);
	}
}
