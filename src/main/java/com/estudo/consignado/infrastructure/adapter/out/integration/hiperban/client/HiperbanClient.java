package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * Cliente HTTP declarativo da API Pública de Consignado CLT da Hiperban.
 *
 * <p>Escrito à mão (e não gerado da spec) porque o 200 do contrato é um
 * {@code oneOf} sem discriminador — o OpenAPI Generator não produz um client
 * desserializável para esse caso.</p>
 */
@HttpExchange("/clt/atendimentos")
public interface HiperbanClient {

	@PostExchange
	IniciarAtendimentoResponse iniciarAtendimento(@RequestBody IniciarAtendimentoRequest request);

	@PostExchange("/{atendimentoId}/bancos/{bancoId}/iniciar-autorizacao")
	IniciarAutorizacaoResponse iniciarAutorizacao(
			@PathVariable String atendimentoId,
			@PathVariable String bancoId);

	@PostExchange("/{atendimentoId}/bancos/{bancoId}/autorizar")
	OfertasBancoResponse autorizar(
			@PathVariable String atendimentoId,
			@PathVariable String bancoId,
			@RequestBody AutorizarBancoRequest request);

	@GetExchange("/{atendimentoId}/bancos/{bancoId}")
	OfertasBancoResponse consultarBanco(
			@PathVariable String atendimentoId,
			@PathVariable String bancoId);
}
