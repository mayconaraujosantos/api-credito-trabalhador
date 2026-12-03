package com.estudo.consignado.infrastructure.config;

import io.swagger.v3.core.util.Yaml;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.io.InputStream;

/**
 * Publica o contrato design-first em {@code /v3/api-docs}, consumido pelo Swagger UI.
 *
 * <p>Sem isso, o springdoc geraria um documento vazio a partir das anotações (ainda não há
 * controllers implementados) e o Swagger UI mostraria um contrato diferente do YAML que
 * gera o código. O YAML continua sendo a única fonte de verdade.</p>
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

	@Bean
	OpenAPI apiConsigClt(@Value("classpath:static/openapi/api-consig-clt-v1.yaml") Resource spec)
			throws IOException {
		try (InputStream in = spec.getInputStream()) {
			return Yaml.mapper().readValue(in, OpenAPI.class);
		}
	}
}
