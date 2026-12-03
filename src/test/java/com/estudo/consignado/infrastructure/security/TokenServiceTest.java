package com.estudo.consignado.infrastructure.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenServiceTest {

	private static final String SECRET = "segredo-de-teste-com-mais-de-32-caracteres-ok";
	private static final String USUARIO = "12345678901";
	private static final String SENHA = "senha123";

	private final JwtProperties properties = new JwtProperties(SECRET, "https://api-consig-clt.local", Duration.ofHours(1));
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	private final AuthenticationManager authenticationManager = authenticationManager();
	private final JwtEncoder jwtEncoder = NimbusJwtEncoder.withSecretKey(properties.chave())
			.algorithm(MacAlgorithm.HS256)
			.build();
	private final JwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(properties.chave())
			.macAlgorithm(MacAlgorithm.HS256)
			.build();

	private final TokenService tokenService = new TokenService(authenticationManager, jwtEncoder, properties);

	@Test
	@DisplayName("gera um JWT com subject, issuer, roles e expiração")
	void geraToken() {
		TokenEmitido token = tokenService.gerar(USUARIO, SENHA);

		assertThat(token.tokenType()).isEqualTo("Bearer");
		assertThat(token.expiresIn()).isEqualTo(3600);
		assertThat(token.accessToken()).isNotBlank();

		Jwt jwt = jwtDecoder.decode(token.accessToken());
		assertThat(jwt.getSubject()).isEqualTo(USUARIO);
		assertThat(jwt.getIssuer().toString()).isEqualTo("https://api-consig-clt.local");
		assertThat(jwt.getClaimAsStringList("roles")).containsExactly("TRABALHADOR");
		assertThat(jwt.getExpiresAt()).isAfter(Instant.now());
	}

	@Test
	@DisplayName("rejeita credenciais inválidas")
	void rejeitaCredenciaisInvalidas() {
		assertThatThrownBy(() -> tokenService.gerar(USUARIO, "senha-errada"))
				.isInstanceOf(BadCredentialsException.class);
	}

	private AuthenticationManager authenticationManager() {
		UserDetailsService users = new InMemoryUserDetailsManager(
				User.withUsername(USUARIO)
						.password(passwordEncoder.encode(SENHA))
						.roles("TRABALHADOR")
						.build());
		var provider = new DaoAuthenticationProvider(users);
		provider.setPasswordEncoder(passwordEncoder);
		return new ProviderManager(provider);
	}
}
