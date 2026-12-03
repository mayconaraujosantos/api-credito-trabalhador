package com.estudo.consignado.application.service;

import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.CodigoOtp;
import com.estudo.consignado.domain.model.Dinheiro;
import com.estudo.consignado.domain.model.Oferta;
import com.estudo.consignado.domain.model.OfertaId;
import com.estudo.consignado.domain.model.OfertasBanco;
import com.estudo.consignado.domain.model.StatusAutorizacao;
import com.estudo.consignado.support.FakeHiperbanPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AutorizarBancoServiceTest {

	private final FakeHiperbanPort hiperban = new FakeHiperbanPort();
	private final AutorizarBancoService service = new AutorizarBancoService(hiperban);

	private final AtendimentoId atendimento = new AtendimentoId("atd_xyz");
	private final BancoId banco = new BancoId("bmg");
	private final CodigoOtp codigo = new CodigoOtp("123456");

	@Test
	@DisplayName("envia o OTP e devolve as ofertas liberadas")
	void enviaOtpEDevolveOfertas() {
		var oferta = new Oferta(new OfertaId("ofr_001"), Dinheiro.de("5000"), Dinheiro.de("250"),
				24, new BigDecimal("1.79"), new BigDecimal("23.45"));
		hiperban.vaiResponderOfertas(new OfertasBanco(banco, StatusAutorizacao.AUTORIZADO, List.of(oferta)));

		OfertasBanco resultado = service.autorizar(atendimento, banco, codigo);

		assertThat(resultado.status()).isEqualTo(StatusAutorizacao.AUTORIZADO);
		assertThat(resultado.ofertas()).containsExactly(oferta);
		assertThat(hiperban.ultimoAtendimento()).isEqualTo(atendimento);
		assertThat(hiperban.ultimoBanco()).isEqualTo(banco);
		assertThat(hiperban.ultimoCodigo()).isEqualTo(codigo);
	}

	@Test
	@DisplayName("propaga OTP inválido como recusa de negócio")
	void propagaOtpInvalido() {
		hiperban.vaiFalhar(new IntegracaoRecusadaException("OTP_INVALIDO", "Código incorreto ou expirado."));

		assertThatThrownBy(() -> service.autorizar(atendimento, banco, codigo))
				.isInstanceOf(IntegracaoRecusadaException.class)
				.hasMessageContaining("OTP_INVALIDO");
	}
}
