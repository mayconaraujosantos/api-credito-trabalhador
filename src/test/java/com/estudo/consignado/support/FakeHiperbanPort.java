package com.estudo.consignado.support;

import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.DadosCliente;

import java.util.Objects;

/**
 * Fake em memória da porta de saída: unit tests de application não tocam HTTP.
 */
public final class FakeHiperbanPort implements HiperbanPort {

	private Atendimento resposta;
	private RuntimeException falha;
	private DadosCliente ultimoCliente;

	public FakeHiperbanPort vaiResponder(Atendimento atendimento) {
		this.resposta = atendimento;
		return this;
	}

	public FakeHiperbanPort vaiFalhar(RuntimeException erro) {
		this.falha = erro;
		return this;
	}

	public DadosCliente ultimoCliente() {
		return ultimoCliente;
	}

	@Override
	public Atendimento iniciarAtendimento(DadosCliente cliente) {
		this.ultimoCliente = cliente;
		if (falha != null) {
			throw falha;
		}
		return Objects.requireNonNull(resposta, "configure o fake com vaiResponder(...)");
	}
}
