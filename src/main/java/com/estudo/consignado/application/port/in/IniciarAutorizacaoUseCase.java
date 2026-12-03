package com.estudo.consignado.application.port.in;

import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;

public interface IniciarAutorizacaoUseCase {

	AutorizacaoBanco iniciar(AtendimentoId atendimentoId, BancoId bancoId);
}
