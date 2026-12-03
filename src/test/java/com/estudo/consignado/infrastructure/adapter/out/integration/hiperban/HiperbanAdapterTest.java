package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.domain.exception.IntegracaoIndisponivelException;
import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.CodigoOtp;
import com.estudo.consignado.domain.model.Cpf;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.Dinheiro;
import com.estudo.consignado.domain.model.Oferta;
import com.estudo.consignado.domain.model.OfertaId;
import com.estudo.consignado.domain.model.OfertasBanco;
import com.estudo.consignado.domain.model.StatusAutorizacao;
import com.estudo.consignado.domain.model.TipoAutorizacao;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;

import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@WireMockTest
class HiperbanAdapterTest {

	private static final String URL_ATENDIMENTOS = "/clt/atendimentos";
	private static final String URL_ATENDIMENTO = URL_ATENDIMENTOS + "/atd_xyz";
	private static final String URL_AUTORIZACAO = URL_ATENDIMENTO + "/bancos/soma/iniciar-autorizacao";
	private static final String URL_BANCO = URL_ATENDIMENTO + "/bancos/soma";
	private static final String URL_AUTORIZAR_BMG = URL_ATENDIMENTO + "/bancos/bmg/autorizar";
	private static final String API_KEY = "hb_test_secret";

	private static final DadosCliente CLIENTE = new DadosCliente(
			new Cpf("12345678901"), "Fulano de Tal", LocalDate.of(1985, 3, 15), "11987654321", null);

	@Test
	@DisplayName("mapeia bancos e autorizações, inclusive tipos desconhecidos")
	void mapeiaAtendimento(WireMockRuntimeInfo wm) {
		stubFor(post(urlEqualTo(URL_ATENDIMENTOS))
				.willReturn(okJson("""
						{
						  "success": true,
						  "atendimento_id": "atd_xyz",
						  "bancos": [
						    {"banco_id": "bmg", "nome": "BMG",
						     "autorizacao": {"tipo": "otp", "instrucao": "SMS",
						                     "reenvio_permitido": true, "expira_em": "2026-09-20T18:30:00Z"}},
						    {"banco_id": "c6", "nome": "C6",
						     "autorizacao": {"tipo": "link", "instrucao": "Envie o link",
						                     "url": "https://autoriza.hiperban.com.br/a/xyz"}},
						    {"banco_id": "facta", "nome": "Facta",
						     "autorizacao": {"tipo": "whatsapp", "instrucao": "Zap",
						                     "referencia": "ref-1"}},
						    {"banco_id": "novo", "nome": "Banco Novo",
						     "autorizacao": {"tipo": "biometria", "instrucao": "Compareça à agência"}}
						  ]
						}
						""")));

		Atendimento atendimento = adapter(wm).iniciarAtendimento(CLIENTE);

		assertThat(atendimento.id().valor()).isEqualTo("atd_xyz");
		assertThat(atendimento.bancos()).hasSize(4);
		assertThat(atendimento.bancos().getFirst().autorizacao()).isInstanceOf(TipoAutorizacao.Otp.class);
		assertThat(atendimento.bancos().get(1).autorizacao()).isInstanceOf(TipoAutorizacao.Link.class);
		assertThat(atendimento.bancos().get(2).autorizacao()).isInstanceOf(TipoAutorizacao.WhatsApp.class);
		assertThat(atendimento.bancos().get(3).autorizacao()).isInstanceOf(TipoAutorizacao.Desconhecido.class);

		verify(postRequestedFor(urlEqualTo(URL_ATENDIMENTOS))
				.withHeader("Authorization", equalTo("Bearer " + API_KEY))
				.withHeader("Content-Type", containing("application/json"))
				.withRequestBody(matchingJsonPath("$.cliente.cpf", equalTo("12345678901")))
				.withRequestBody(matchingJsonPath("$.cliente.data_nascimento", equalTo("1985-03-15"))));
	}

	@Test
	@DisplayName("HTTP 200 com success=false vira recusa de negócio com o código do parceiro")
	void erroDeNegocioVemComHttp200(WireMockRuntimeInfo wm) {
		stubFor(post(urlEqualTo(URL_ATENDIMENTOS))
				.willReturn(okJson("""
						{"success": false, "error_code": "CLIENTE_INVALIDO", "error": "CPF inválido."}
						""")));

		assertThatThrownBy(() -> adapter(wm).iniciarAtendimento(CLIENTE))
				.isInstanceOf(IntegracaoRecusadaException.class)
				.hasMessageContaining("CLIENTE_INVALIDO")
				.hasMessageContaining("CPF inválido.");
	}

	@Test
	@DisplayName("erro HTTP vira indisponibilidade da integração")
	void erroHttpViraIndisponibilidade(WireMockRuntimeInfo wm) {
		stubFor(post(urlEqualTo(URL_ATENDIMENTOS)).willReturn(serverError()));

		assertThatThrownBy(() -> adapter(wm).iniciarAtendimento(CLIENTE))
				.isInstanceOf(IntegracaoIndisponivelException.class);
	}

	@Test
	@DisplayName("iniciar autorização mapeia o link do banco")
	void iniciarAutorizacaoMapeiaLink(WireMockRuntimeInfo wm) {
		stubFor(post(urlEqualTo(URL_AUTORIZACAO))
				.willReturn(okJson("""
						{
						  "success": true,
						  "banco_id": "soma",
						  "autorizacao": {
						    "tipo": "link",
						    "instrucao": "Envie este link ao cliente para autorizar.",
						    "url": "https://autoriza.hiperban.com.br/a/xyz"
						  }
						}
						""")));

		AutorizacaoBanco autorizacao = adapter(wm)
				.iniciarAutorizacao(new AtendimentoId("atd_xyz"), new BancoId("soma"));

		assertThat(autorizacao.bancoId()).isEqualTo(new BancoId("soma"));
		assertThat(autorizacao.autorizacao()).isEqualTo(
				new TipoAutorizacao.Link("Envie este link ao cliente para autorizar.",
						"https://autoriza.hiperban.com.br/a/xyz"));

		verify(postRequestedFor(urlEqualTo(URL_AUTORIZACAO))
				.withHeader("Authorization", equalTo("Bearer " + API_KEY)));
	}

	@Test
	@DisplayName("autorizar com OTP mapeia ofertas e converte valores em BigDecimal")
	void autorizarComOtpMapeiaOfertas(WireMockRuntimeInfo wm) {
		stubFor(post(urlEqualTo(URL_AUTORIZAR_BMG))
				.willReturn(okJson("""
						{
						  "success": true,
						  "banco_id": "bmg",
						  "status_autorizacao": "autorizado",
						  "ofertas": [
						    {
						      "oferta_id": "ofr_001",
						      "valor_liberado": 5000.00,
						      "valor_parcela": 250.00,
						      "prazo_meses": 24,
						      "taxa_juros_mensal": 1.79,
						      "cet_anual": 23.45
						    }
						  ]
						}
						""")));

		OfertasBanco resultado = adapter(wm).autorizar(
				new AtendimentoId("atd_xyz"), new BancoId("bmg"), new CodigoOtp("123456"));

		assertThat(resultado.status()).isEqualTo(StatusAutorizacao.AUTORIZADO);
		assertThat(resultado.ofertas()).containsExactly(new Oferta(
				new OfertaId("ofr_001"), Dinheiro.de("5000.00"), Dinheiro.de("250.00"),
				24, new java.math.BigDecimal("1.79"), new java.math.BigDecimal("23.45")));

		verify(postRequestedFor(urlEqualTo(URL_AUTORIZAR_BMG))
				.withRequestBody(matchingJsonPath("$.codigo", equalTo("123456"))));
	}

	@Test
	@DisplayName("polling do banco devolve status aguardando sem ofertas")
	void consultarBancoAguardando(WireMockRuntimeInfo wm) {
		stubFor(get(urlEqualTo(URL_BANCO))
				.willReturn(okJson("""
						{"success": true, "banco_id": "soma", "status_autorizacao": "aguardando", "ofertas": []}
						""")));

		OfertasBanco resultado = adapter(wm)
				.consultarBanco(new AtendimentoId("atd_xyz"), new BancoId("soma"));

		assertThat(resultado.status()).isEqualTo(StatusAutorizacao.AGUARDANDO);
		assertThat(resultado.ofertas()).isEmpty();

		verify(getRequestedFor(urlEqualTo(URL_BANCO)));
	}

	@Test
	@DisplayName("OTP inválido vem com HTTP 200 e vira recusa de negócio")
	void otpInvalidoViraRecusa(WireMockRuntimeInfo wm) {
		stubFor(post(urlEqualTo(URL_AUTORIZAR_BMG))
				.willReturn(okJson("""
						{"success": false, "error_code": "OTP_INVALIDO", "error": "Código incorreto ou expirado."}
						""")));

		assertThatThrownBy(() -> adapter(wm).autorizar(
				new AtendimentoId("atd_xyz"), new BancoId("bmg"), new CodigoOtp("000000")))
				.isInstanceOf(IntegracaoRecusadaException.class)
				.hasMessageContaining("OTP_INVALIDO")
				.hasMessageContaining("Código incorreto ou expirado.");
	}

	private HiperbanAdapter adapter(WireMockRuntimeInfo wm) {
		var properties = new HiperbanProperties(
				URI.create(wm.getHttpBaseUrl()), API_KEY, Duration.ofSeconds(2), Duration.ofSeconds(5));
		return new HiperbanAdapter(new HiperbanClientConfig().hiperbanClient(properties), new HiperbanMapper());
	}
}
