package com.estudo.consignado.application.service;

import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.OfertasBanco;
import com.estudo.consignado.domain.model.StatusAutorizacao;
import com.estudo.consignado.support.FakeHiperbanPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConsultarOfertasServiceTest {

	private final FakeHiperbanPort hiperban = new FakeHiperbanPort();
	private final ConsultarOfertasService service = new ConsultarOfertasService(hiperban);

	private final AtendimentoId atendimento = new AtendimentoId("atd_xyz");
	private final BancoId banco = new BancoId("soma");

	@Test
	@DisplayName("devolve o estado de polling do banco, ainda sem ofertas")
	void devolveEstadoDePolling() {
		var esperado = new OfertasBanco(banco, StatusAutorizacao.AGUARDANDO, List.of());
		hiperban.vaiResponderOfertas(esperado);

		OfertasBanco resultado = service.consultar(atendimento, banco);

		assertThat(resultado.status()).isEqualTo(StatusAutorizacao.AGUARDANDO);
		assertThat(resultado.ofertas()).isEmpty();
		assertThat(hiperban.ultimoAtendimento()).isEqualTo(atendimento);
		assertThat(hiperban.ultimoBanco()).isEqualTo(banco);
	}
}
