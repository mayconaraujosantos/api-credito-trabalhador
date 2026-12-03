package com.estudo.consignado.infrastructure.config;

import com.estudo.consignado.application.port.in.ConsultarOfertasUseCase;
import com.estudo.consignado.application.port.out.UsuarioRepositoryPort;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.OfertasBanco;
import com.estudo.consignado.domain.model.StatusAutorizacao;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testa a política de segurança de ponta a ponta: emissão do JWT, bloqueio
 * sem token e acesso ao endpoint protegido com o token emitido.
 */
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

	private static final String URL_TOKEN = "/api/v1/auth/token";
	private static final String URL_OFERTAS = "/api/v1/atendimentos/atd_xyz/bancos/bmg/ofertas";
	private static final String USUARIO = "12345678901";
	private static final String SENHA = "senha-teste";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UsuarioRepositoryPort usuarios;

	@MockitoBean
	private ConsultarOfertasUseCase consultarOfertas;

	@Test
	@DisplayName("usuário de teste é semeado no banco com a senha em hash BCrypt")
	void usuarioSemeadoNoBanco() {
		var usuario = usuarios.buscarPorUsername(USUARIO).orElseThrow();

		assertThat(usuario.senhaHash()).startsWith("$2");
		assertThat(usuario.senhaHash()).isNotEqualTo(SENHA);
		assertThat(usuario.roles()).contains("TRABALHADOR");
		assertThat(usuario.ativo()).isTrue();
	}

	@Test
	@DisplayName("endpoint protegido sem token devolve 401 em application/problem+json")
	void semTokenDevolve401() throws Exception {
		mvc.perform(get(URL_OFERTAS))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.title").value("Não autorizado"));
	}

	@Test
	@DisplayName("token inválido devolve 401")
	void tokenInvalidoDevolve401() throws Exception {
		mvc.perform(get(URL_OFERTAS)
						.header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	@DisplayName("credenciais inválidas no /auth/token devolvem 401")
	void credenciaisInvalidasDevolvem401() throws Exception {
		mvc.perform(post(URL_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "%s", "password": "errada"}
								""".formatted(USUARIO)))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Não autorizado"));
	}

	@Test
	@DisplayName("token emitido dá acesso ao endpoint protegido")
	void tokenEmitidoAcessaEndpointProtegido() throws Exception {
		given(consultarOfertas.consultar(any(), any())).willReturn(new OfertasBanco(
				new BancoId("bmg"), StatusAutorizacao.AGUARDANDO, List.of()));

		String resposta = mvc.perform(post(URL_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "%s", "password": "%s"}
								""".formatted(USUARIO, SENHA)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andReturn().getResponse().getContentAsString();

		String token = JsonPath.read(resposta, "$.accessToken");

		mvc.perform(get(URL_OFERTAS)
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bancoId").value("bmg"))
				.andExpect(jsonPath("$.status").value("AGUARDANDO"));
	}

	@Test
	@DisplayName("token sem a role exigida devolve 403")
	void tokenSemRoleDevolve403() throws Exception {
		// Emitido com as mesmas chaves/propriedades do contexto, mas sem ROLE_TRABALHADOR.
		var properties = new com.estudo.consignado.infrastructure.security.JwtProperties(
				"segredo-de-teste-com-mais-de-32-caracteres-ok", "https://api-consig-clt.local", java.time.Duration.ofHours(1));
		var jwtEncoder = org.springframework.security.oauth2.jwt.NimbusJwtEncoder
				.withSecretKey(properties.chave())
				.algorithm(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256)
				.build();
		var claims = org.springframework.security.oauth2.jwt.JwtClaimsSet.builder()
				.issuer(properties.issuer())
				.subject(USUARIO)
				.issuedAt(java.time.Instant.now())
				.expiresAt(java.time.Instant.now().plus(properties.ttl()))
				.claim("roles", List.of("SISTEMA_FOLHA"))
				.build();
		String token = jwtEncoder.encode(org.springframework.security.oauth2.jwt.JwtEncoderParameters.from(claims))
				.getTokenValue();

		mvc.perform(get(URL_OFERTAS)
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(403));
	}
}
