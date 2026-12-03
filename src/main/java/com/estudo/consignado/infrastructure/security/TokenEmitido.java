package com.estudo.consignado.infrastructure.security;

/**
 * Token emitido pelo endpoint de autenticação, independente do DTO web.
 */
public record TokenEmitido(String accessToken, String tokenType, long expiresIn) {
}
