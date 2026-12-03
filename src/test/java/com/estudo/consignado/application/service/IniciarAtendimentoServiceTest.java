package com.estudo.consignado.application.service;

import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.Banco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.Cpf;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.TipoAutorizacao;
import com.estudo.consignado.support.FakeHiperbanPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IniciarAtendimentoServiceTest {

	private final FakeHiperbanPort hiperban = new FakeHiperbanPort();
	private final IniciarAtendimentoService service = new IniciarAtendimentoService(hiperban);

	private final DadosCliente cliente = new DadosCliente(
			new Cpf("12345678901"), "Fulano de Tal", LocalDate.of(1985, 3, 15), "11987654321", "fulano@email.com");

	@Test
	@DisplayName("delega para a porta e devolve o atendimento com os bancos")
	void delegaParaAPorta() {
		var atendimento = new Atendimento(new AtendimentoId("atd_xyz"), List.of(
				new Banco(new BancoId("bmg"), "BMG", new TipoAutorizacao.Otp("SMS", true, null))));
		hiperban.vaiResponder(atendimento);

		Atendimento resultado = service.executar(cliente);

		assertThat(resultado).isEqualTo(atendimento);
		assertThat(hiperban.ultimoCliente()).isEqualTo(cliente);
	}

	@Test
	@DisplayName("propaga recusa de negócio da integração")
	void propagaRecusaDeNegocio() {
		hiperban.vaiFalhar(new IntegracaoRecusadaException("CLIENTE_INVALIDO", "CPF inválido."));

		assertThatThrownBy(() -> service.executar(cliente))
				.isInstanceOf(IntegracaoRecusadaException.class)
				.hasMessageContaining("CLIENTE_INVALIDO");
	}
}
