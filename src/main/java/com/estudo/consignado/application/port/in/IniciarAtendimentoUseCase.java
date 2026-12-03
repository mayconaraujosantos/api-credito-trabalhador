package com.estudo.consignado.application.port.in;

import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.DadosCliente;

public interface IniciarAtendimentoUseCase {

	Atendimento executar(DadosCliente cliente);
}
