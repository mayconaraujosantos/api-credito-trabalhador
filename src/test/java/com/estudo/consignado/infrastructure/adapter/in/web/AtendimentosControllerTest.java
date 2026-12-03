package com.estudo.consignado.infrastructure.adapter.in.web;

import com.estudo.consignado.application.port.in.IniciarAtendimentoUseCase;
import com.estudo.consignado.domain.exception.IntegracaoIndisponivelException;
import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.Banco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.Cpf;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.TipoAutorizacao;
import com.estudo.consignado.infrastructure.config.WebConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa o adapter de entrada isolado: controller + mapeamento DTO↔domínio +
 * tradução de exceções para {@code application/problem+json}.
 */
@WebMvcTest(controllers = AtendimentosController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({AtendimentoWebMapper.class, WebConfig.class})
class AtendimentosControllerTest {

	private static final String PAYLOAD = """
			{
			  "cpf": "12345678901",
			  "nome": "Fulano de Tal",
			  "dataNascimento": "1985-03-15",
			  "telefone": "11987654321",
			  "email": "fulano@email.com"
			}
			""";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private IniciarAtendimentoUseCase iniciarAtendimento;

	@Test
	@DisplayName("POST /atendimentos devolve 201 com o atendimento e os bancos mapeados")
	void iniciaAtendimento() throws Exception {
		given(iniciarAtendimento.executar(any())).willReturn(new Atendimento(
				new AtendimentoId("atd_xyz"),
				List.of(
						new Banco(new BancoId("bmg"), "Banco BMG",
								new TipoAutorizacao.Otp("SMS enviado", true,
										Instant.parse("2026-12-03T18:00:00Z"))),
						new Banco(new BancoId("c6"), "C6 Bank",
								new TipoAutorizacao.Link("Acesse o link",
										"https://autoriza.hiperban.com.br/a/xyz")))));

		mvc.perform(post("/api/v1/atendimentos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(PAYLOAD))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.atendimentoId").value("atd_xyz"))
				.andExpect(jsonPath("$.bancos.length()").value(2))
				.andExpect(jsonPath("$.bancos[0].bancoId").value("bmg"))
				.andExpect(jsonPath("$.bancos[0].nome").value("Banco BMG"))
				.andExpect(jsonPath("$.bancos[0].autorizacao.tipo").value("OTP"))
				.andExpect(jsonPath("$.bancos[0].autorizacao.instrucao").value("SMS enviado"))
				.andExpect(jsonPath("$.bancos[0].autorizacao.reenvioPermitido").value(true))
				.andExpect(jsonPath("$.bancos[0].autorizacao.expiraEm")
						.value("2026-12-03T18:00:00Z"))
				.andExpect(jsonPath("$.bancos[1].autorizacao.tipo").value("LINK"))
				.andExpect(jsonPath("$.bancos[1].autorizacao.url")
						.value("https://autoriza.hiperban.com.br/a/xyz"));

		ArgumentCaptor<DadosCliente> cliente = ArgumentCaptor.forClass(DadosCliente.class);
		then(iniciarAtendimento).should().executar(cliente.capture());
		assertThat(cliente.getValue()).isEqualTo(new DadosCliente(
				new Cpf("12345678901"), "Fulano de Tal", LocalDate.of(1985, 3, 15),
				"11987654321", "fulano@email.com"));
	}

	@Test
	@DisplayName("CPF fora do formato devolve 400 em application/problem+json")
	void cpfInvalidoDevolve400() throws Exception {
		mvc.perform(post("/api/v1/atendimentos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(PAYLOAD.replace("12345678901", "123")))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.title").value("Requisição inválida"));

		then(iniciarAtendimento).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("recusa de negócio do parceiro devolve 422 com o código")
	void recusaDeNegocioDevolve422() throws Exception {
		given(iniciarAtendimento.executar(any()))
				.willThrow(new IntegracaoRecusadaException("CLIENTE_INVALIDO", "CPF inválido."));

		mvc.perform(post("/api/v1/atendimentos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(PAYLOAD))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(422))
				.andExpect(jsonPath("$.title").value("Regra de negócio violada"))
				.andExpect(jsonPath("$.codigo").value("CLIENTE_INVALIDO"));
	}

	@Test
	@DisplayName("indisponibilidade do parceiro devolve 502")
	void indisponibilidadeDevolve502() throws Exception {
		given(iniciarAtendimento.executar(any()))
				.willThrow(new IntegracaoIndisponivelException("timeout", null));

		mvc.perform(post("/api/v1/atendimentos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(PAYLOAD))
				.andExpect(status().isBadGateway())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(502))
				.andExpect(jsonPath("$.title").value("Integração indisponível"));
	}
}
