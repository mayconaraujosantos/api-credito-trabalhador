package com.estudo.consignado.application.port.out;

import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.CodigoOtp;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.OfertasBanco;

/**
 * Porta de saída para a API de Consignado CLT da Hiperban.
 * Os tipos são do domínio — o parceiro é um detalhe do adapter.
 */
public interface HiperbanPort {

	Atendimento iniciarAtendimento(DadosCliente cliente);

	AutorizacaoBanco iniciarAutorizacao(AtendimentoId atendimentoId, BancoId bancoId);

	OfertasBanco autorizar(AtendimentoId atendimentoId, BancoId bancoId, CodigoOtp codigo);

	OfertasBanco consultarBanco(AtendimentoId atendimentoId, BancoId bancoId);
}
