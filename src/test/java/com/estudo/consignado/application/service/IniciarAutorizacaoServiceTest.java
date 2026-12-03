package com.estudo.consignado.application.service;

import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.TipoAutorizacao;
import com.estudo.consignado.support.FakeHiperbanPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IniciarAutorizacaoServiceTest {

	private final FakeHiperbanPort hiperban = new FakeHiperbanPort();
	private final IniciarAutorizacaoService service = new IniciarAutorizacaoService(hiperban);

	private final AtendimentoId atendimento = new AtendimentoId("atd_xyz");
	private final BancoId banco = new BancoId("soma");

	@Test
	@DisplayName("delega para a porta com atendimento e banco")
	void delegaParaAPorta() {
		var esperado = new AutorizacaoBanco(banco,
				new TipoAutorizacao.Link("Envie o link", "https://autoriza/x"));
		hiperban.vaiResponderAutorizacao(esperado);

		AutorizacaoBanco resultado = service.iniciar(atendimento, banco);

		assertThat(resultado).isEqualTo(esperado);
		assertThat(hiperban.ultimoAtendimento()).isEqualTo(atendimento);
		assertThat(hiperban.ultimoBanco()).isEqualTo(banco);
	}

	@Test
	@DisplayName("propaga recusa de negócio da integração")
	void propagaRecusaDeNegocio() {
		hiperban.vaiFalhar(new IntegracaoRecusadaException("BANCO_INDISPONIVEL", "Banco fora do ar."));

		assertThatThrownBy(() -> service.iniciar(atendimento, banco))
				.isInstanceOf(IntegracaoRecusadaException.class)
				.hasMessageContaining("BANCO_INDISPONIVEL");
	}
}
