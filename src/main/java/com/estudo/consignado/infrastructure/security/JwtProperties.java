package com.estudo.consignado.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/**
 * Configuração do JWT stateless (HS256).
 *
 * <p>O segredo precisa ter pelo menos 32 bytes (256 bits). Em produção defina
 * {@code JWT_SECRET}; o valor padrão do {@code application.yml} é só para dev/testes.</p>
 */
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(String secret, String issuer, Duration ttl) {

	private static final int TAMANHO_MINIMO_BYTES = 32;

	public JwtProperties {
		Objects.requireNonNull(secret, "security.jwt.secret é obrigatório");
		if (secret.getBytes(StandardCharsets.UTF_8).length < TAMANHO_MINIMO_BYTES) {
			throw new IllegalArgumentException("security.jwt.secret deve ter pelo menos 32 bytes (256 bits)");
		}
		issuer = issuer == null || issuer.isBlank() ? "https://api-consig-clt.local" : issuer;
		ttl = ttl == null || ttl.isZero() || ttl.isNegative() ? Duration.ofHours(1) : ttl;
	}

	public SecretKey chave() {
		return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
	}
}
