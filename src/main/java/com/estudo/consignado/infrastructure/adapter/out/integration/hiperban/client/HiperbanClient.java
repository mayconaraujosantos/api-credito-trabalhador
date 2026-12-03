package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * Cliente HTTP declarativo da API Pública de Consignado CLT da Hiperban.
 *
 * <p>Escrito à mão (e não gerado da spec) porque o 200 do contrato é um
 * {@code oneOf} sem discriminador — o OpenAPI Generator não produz um client
 * desserializável para esse caso. São poucos endpoints e o mapeamento explícito
 * deixa a anti-corruption layer visível.</p>
 */
@HttpExchange("/clt/atendimentos")
public interface HiperbanClient {

	@PostExchange
	IniciarAtendimentoResponse iniciarAtendimento(@RequestBody IniciarAtendimentoRequest request);
}
