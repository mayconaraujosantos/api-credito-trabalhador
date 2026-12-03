package com.estudo.consignado.application.port.in;

import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.OfertasBanco;

public interface ConsultarOfertasUseCase {

	OfertasBanco consultar(AtendimentoId atendimentoId, BancoId bancoId);
}
