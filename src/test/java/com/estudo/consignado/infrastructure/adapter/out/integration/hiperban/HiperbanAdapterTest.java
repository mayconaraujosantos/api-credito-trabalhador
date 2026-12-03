package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.domain.exception.IntegracaoIndisponivelException;
import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.Cpf;
import com.estudo.consignado.domain.model.DadosCliente;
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

	private HiperbanAdapter adapter(WireMockRuntimeInfo wm) {
		var properties = new HiperbanProperties(
				URI.create(wm.getHttpBaseUrl()), API_KEY, Duration.ofSeconds(2), Duration.ofSeconds(5));
		return new HiperbanAdapter(new HiperbanClientConfig().hiperbanClient(properties), new HiperbanMapper());
	}
}
