package com.estudo.consignado.support;

import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.CodigoOtp;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.OfertasBanco;

import java.util.Objects;

/**
 * Fake em memória da porta de saída: unit tests de application não tocam HTTP.
 */
public final class FakeHiperbanPort implements HiperbanPort {

	private Atendimento atendimento;
	private AutorizacaoBanco autorizacao;
	private OfertasBanco ofertas;
	private RuntimeException falha;

	private DadosCliente ultimoCliente;
	private AtendimentoId ultimoAtendimento;
	private BancoId ultimoBanco;
	private CodigoOtp ultimoCodigo;

	public FakeHiperbanPort vaiResponder(Atendimento atendimento) {
		this.atendimento = atendimento;
		return this;
	}

	public FakeHiperbanPort vaiResponderAutorizacao(AutorizacaoBanco autorizacao) {
		this.autorizacao = autorizacao;
		return this;
	}

	public FakeHiperbanPort vaiResponderOfertas(OfertasBanco ofertas) {
		this.ofertas = ofertas;
		return this;
	}

	public FakeHiperbanPort vaiFalhar(RuntimeException erro) {
		this.falha = erro;
		return this;
	}

	public DadosCliente ultimoCliente() {
		return ultimoCliente;
	}

	public AtendimentoId ultimoAtendimento() {
		return ultimoAtendimento;
	}

	public BancoId ultimoBanco() {
		return ultimoBanco;
	}

	public CodigoOtp ultimoCodigo() {
		return ultimoCodigo;
	}

	@Override
	public Atendimento iniciarAtendimento(DadosCliente cliente) {
		this.ultimoCliente = cliente;
		falharSeConfigurado();
		return Objects.requireNonNull(atendimento, "configure o fake com vaiResponder(...)");
	}

	@Override
	public AutorizacaoBanco iniciarAutorizacao(AtendimentoId atendimentoId, BancoId bancoId) {
		this.ultimoAtendimento = atendimentoId;
		this.ultimoBanco = bancoId;
		falharSeConfigurado();
		return Objects.requireNonNull(autorizacao, "configure o fake com vaiResponderAutorizacao(...)");
	}

	@Override
	public OfertasBanco autorizar(AtendimentoId atendimentoId, BancoId bancoId, CodigoOtp codigo) {
		this.ultimoAtendimento = atendimentoId;
		this.ultimoBanco = bancoId;
		this.ultimoCodigo = codigo;
		falharSeConfigurado();
		return Objects.requireNonNull(ofertas, "configure o fake com vaiResponderOfertas(...)");
	}

	@Override
	public OfertasBanco consultarBanco(AtendimentoId atendimentoId, BancoId bancoId) {
		this.ultimoAtendimento = atendimentoId;
		this.ultimoBanco = bancoId;
		falharSeConfigurado();
		return Objects.requireNonNull(ofertas, "configure o fake com vaiResponderOfertas(...)");
	}

	private void falharSeConfigurado() {
		if (falha != null) {
			throw falha;
		}
	}
}
