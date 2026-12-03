package com.estudo.consignado.infrastructure.adapter.in.web;

import com.estudo.consignado.infrastructure.adapter.in.web.openapi.AuthApi;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.TokenRequest;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.TokenResponse;
import com.estudo.consignado.infrastructure.security.TokenEmitido;
import com.estudo.consignado.infrastructure.security.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * Adapter de entrada do {@code POST /api/v1/auth/token}: valida a credencial e
 * devolve o JWT no formato do contrato.
 */
@RestController
public class AutenticacaoController implements AuthApi {

	private final TokenService tokenService;

	public AutenticacaoController(TokenService tokenService) {
		this.tokenService = Objects.requireNonNull(tokenService, "tokenService é obrigatório");
	}

	@Override
	public ResponseEntity<TokenResponse> gerarToken(TokenRequest tokenRequest) {
		TokenEmitido token = tokenService.gerar(tokenRequest.getUsername(), tokenRequest.getPassword());
		return ResponseEntity.ok(new TokenResponse(token.accessToken(), token.tokenType(), token.expiresIn()));
	}
}
