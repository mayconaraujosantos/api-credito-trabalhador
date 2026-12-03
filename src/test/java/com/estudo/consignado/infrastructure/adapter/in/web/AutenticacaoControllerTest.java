package com.estudo.consignado.infrastructure.adapter.in.web;

import com.estudo.consignado.infrastructure.config.WebConfig;
import com.estudo.consignado.infrastructure.security.TokenEmitido;
import com.estudo.consignado.infrastructure.security.TokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AutenticacaoController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(WebConfig.class)
class AutenticacaoControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private TokenService tokenService;

	@Test
	@DisplayName("POST /auth/token devolve o JWT emitido")
	void geraToken() throws Exception {
		given(tokenService.gerar("12345678901", "senha123"))
				.willReturn(new TokenEmitido("jwt-assinado", "Bearer", 3600));

		mvc.perform(post("/api/v1/auth/token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "12345678901", "password": "senha123"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").value("jwt-assinado"))
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.expiresIn").value(3600));

		then(tokenService).should().gerar("12345678901", "senha123");
	}

	@Test
	@DisplayName("credenciais inválidas devolvem 401 em application/problem+json")
	void credenciaisInvalidas() throws Exception {
		given(tokenService.gerar("12345678901", "errada"))
				.willThrow(new BadCredentialsException("Credenciais inválidas"));

		mvc.perform(post("/api/v1/auth/token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username": "12345678901", "password": "errada"}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.title").value("Não autorizado"));
	}
}
