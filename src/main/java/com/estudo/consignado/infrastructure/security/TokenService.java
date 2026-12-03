package com.estudo.consignado.infrastructure.security;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Autentica a credencial e emite um JWT assinado com as roles do usuário.
 * A emissão fica na infraestrutura: o domínio e os casos de uso não conhecem JWT.
 */
@Component
public class TokenService {

	private static final String TOKEN_TYPE = "Bearer";
	private static final String ROLE_PREFIX = "ROLE_";

	private final AuthenticationManager authenticationManager;
	private final JwtEncoder jwtEncoder;
	private final JwtProperties properties;

	public TokenService(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder, JwtProperties properties) {
		this.authenticationManager = Objects.requireNonNull(authenticationManager, "authenticationManager é obrigatório");
		this.jwtEncoder = Objects.requireNonNull(jwtEncoder, "jwtEncoder é obrigatório");
		this.properties = Objects.requireNonNull(properties, "jwtProperties é obrigatório");
	}

	public TokenEmitido gerar(String username, String password) {
		Authentication autenticacao = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(username, password));

		Instant agora = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(properties.issuer())
				.subject(autenticacao.getName())
				.issuedAt(agora)
				.expiresAt(agora.plus(properties.ttl()))
				.claim("roles", roles(autenticacao))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new TokenEmitido(token, TOKEN_TYPE, properties.ttl().toSeconds());
	}

	private List<String> roles(Authentication autenticacao) {
		return autenticacao.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.filter(autoridade -> autoridade.startsWith(ROLE_PREFIX))
				.map(autoridade -> autoridade.substring(ROLE_PREFIX.length()))
				.toList();
	}
}
