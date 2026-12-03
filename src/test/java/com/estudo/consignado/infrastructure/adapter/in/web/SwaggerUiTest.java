package com.estudo.consignado.infrastructure.adapter.in.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Garante que a documentação interativa continua servindo o contrato design-first
 * (e não um doc vazio gerado por anotações).
 */
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class SwaggerUiTest {

	@Autowired
	private MockMvc mvc;

	@Test
	@DisplayName("Swagger UI está disponível")
	void swaggerUiDisponivel() throws Exception {
		mvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Swagger UI")));
	}

	@Test
	@DisplayName("/v3/api-docs devolve o contrato design-first, não um doc vazio")
	void apiDocsDevolveContratoDesignFirst() throws Exception {
		mvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("API Consignado CLT"))
				.andExpect(jsonPath("$.paths['/simulacoes']").exists());
	}

	@Test
	@DisplayName("contrato design-first também é servido como recurso estático")
	void contratoDesignFirstDisponivel() throws Exception {
		mvc.perform(get("/openapi/api-consig-clt-v1.yaml"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("openapi: 3.0.3")));
	}
}
