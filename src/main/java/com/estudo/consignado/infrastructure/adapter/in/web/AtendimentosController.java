package com.estudo.consignado.infrastructure.adapter.in.web;

import com.estudo.consignado.application.port.in.IniciarAtendimentoUseCase;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.AtendimentosApi;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AtendimentoRequest;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AtendimentoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * Adapter de entrada HTTP do fluxo de atendimento.
 *
 * <p>Implementa a interface gerada pela spec design-first: o mapeamento de rota,
 * verbo e validação vem do contrato, não de anotações duplicadas aqui.</p>
 */
@RestController
public class AtendimentosController implements AtendimentosApi {

	private final IniciarAtendimentoUseCase iniciarAtendimento;
	private final AtendimentoWebMapper mapper;

	public AtendimentosController(IniciarAtendimentoUseCase iniciarAtendimento, AtendimentoWebMapper mapper) {
		this.iniciarAtendimento = Objects.requireNonNull(iniciarAtendimento, "caso de uso é obrigatório");
		this.mapper = Objects.requireNonNull(mapper, "mapper é obrigatório");
	}

	@Override
	public ResponseEntity<AtendimentoResponse> iniciarAtendimento(AtendimentoRequest atendimentoRequest) {
		Atendimento atendimento = iniciarAtendimento.executar(mapper.toDomain(atendimentoRequest));
		return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(atendimento));
	}
}
