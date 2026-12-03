package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

/**
 * Corpo de {@code POST .../bancos/{banco_id}/autorizar} (apenas autorização OTP).
 */
public record AutorizarBancoRequest(String codigo) {
}
