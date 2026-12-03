package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;

/**
 * Configuração da integração com a API Pública de Consignado CLT da Hiperban.
 *
 * <p>A API key nunca é versionada nem exposta ao front: vem de variável de ambiente
 * ({@code hb_test_...} no sandbox, {@code hb_live_...} em produção).</p>
 */
@ConfigurationProperties(prefix = "hiperban")
public record HiperbanProperties(
		URI baseUrl,
		String apiKey,
		Duration connectTimeout,
		Duration readTimeout) {

	public HiperbanProperties {
		Objects.requireNonNull(baseUrl, "hiperban.base-url é obrigatório");
		Objects.requireNonNull(apiKey, "hiperban.api-key é obrigatório");
		connectTimeout = connectTimeout == null ? Duration.ofSeconds(3) : connectTimeout;
		readTimeout = readTimeout == null ? Duration.ofSeconds(10) : readTimeout;
	}
}
