package com.estudo.consignado.application.port.out;

import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.DadosCliente;

/**
 * Porta de saída para a API de Consignado CLT da Hiperban.
 * Os tipos são do domínio — o parceiro é um detalhe do adapter.
 */
public interface HiperbanPort {

	Atendimento iniciarAtendimento(DadosCliente cliente);
}
