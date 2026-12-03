package com.estudo.consignado.infrastructure.adapter.in.web;

import com.estudo.consignado.application.port.in.AutorizarBancoUseCase;
import com.estudo.consignado.application.port.in.ConsultarOfertasUseCase;
import com.estudo.consignado.application.port.in.IniciarAtendimentoUseCase;
import com.estudo.consignado.application.port.in.IniciarAutorizacaoUseCase;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.OfertasBanco;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.AtendimentosApi;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AtendimentoRequest;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AtendimentoResponse;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AutorizacaoResponse;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AutorizarRequest;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.OfertasBancoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * Adapter de entrada HTTP do fluxo de atendimento e autorização bancária.
 *
 * <p>Implementa a interface gerada pela spec design-first: o mapeamento de rota,
 * verbo e validação vem do contrato, não de anotações duplicadas aqui.</p>
 */
@RestController
public class AtendimentosController implements AtendimentosApi {

	private final IniciarAtendimentoUseCase iniciarAtendimento;
	private final IniciarAutorizacaoUseCase iniciarAutorizacao;
	private final AutorizarBancoUseCase autorizarBanco;
	private final ConsultarOfertasUseCase consultarOfertas;
	private final AtendimentoWebMapper mapper;

	public AtendimentosController(
			IniciarAtendimentoUseCase iniciarAtendimento,
			IniciarAutorizacaoUseCase iniciarAutorizacao,
			AutorizarBancoUseCase autorizarBanco,
			ConsultarOfertasUseCase consultarOfertas,
			AtendimentoWebMapper mapper) {
		this.iniciarAtendimento = Objects.requireNonNull(iniciarAtendimento, "caso de uso é obrigatório");
		this.iniciarAutorizacao = Objects.requireNonNull(iniciarAutorizacao, "caso de uso é obrigatório");
		this.autorizarBanco = Objects.requireNonNull(autorizarBanco, "caso de uso é obrigatório");
		this.consultarOfertas = Objects.requireNonNull(consultarOfertas, "caso de uso é obrigatório");
		this.mapper = Objects.requireNonNull(mapper, "mapper é obrigatório");
	}

	@Override
	public ResponseEntity<AtendimentoResponse> iniciarAtendimento(AtendimentoRequest atendimentoRequest) {
		Atendimento atendimento = iniciarAtendimento.executar(mapper.toDomain(atendimentoRequest));
		return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(atendimento));
	}

	@Override
	public ResponseEntity<AutorizacaoResponse> iniciarAutorizacao(String atendimentoId, String bancoId) {
		AutorizacaoBanco autorizacao = iniciarAutorizacao.iniciar(
				new AtendimentoId(atendimentoId), new BancoId(bancoId));
		return ResponseEntity.ok(mapper.toResponse(autorizacao));
	}

	@Override
	public ResponseEntity<OfertasBancoResponse> autorizarBanco(
			String atendimentoId, String bancoId, AutorizarRequest autorizarRequest) {
		OfertasBanco ofertas = autorizarBanco.autorizar(
				new AtendimentoId(atendimentoId),
				new BancoId(bancoId),
				mapper.toDomain(autorizarRequest));
		return ResponseEntity.ok(mapper.toResponse(ofertas));
	}

	@Override
	public ResponseEntity<OfertasBancoResponse> consultarOfertas(String atendimentoId, String bancoId) {
		OfertasBanco ofertas = consultarOfertas.consultar(
				new AtendimentoId(atendimentoId), new BancoId(bancoId));
		return ResponseEntity.ok(mapper.toResponse(ofertas));
	}
}
