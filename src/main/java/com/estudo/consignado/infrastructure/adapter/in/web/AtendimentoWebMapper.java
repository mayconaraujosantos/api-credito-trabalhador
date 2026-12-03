package com.estudo.consignado.infrastructure.adapter.in.web;

import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.Banco;
import com.estudo.consignado.domain.model.Cpf;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.TipoAutorizacao;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AtendimentoRequest;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AtendimentoResponse;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.AutorizacaoResponse;
import com.estudo.consignado.infrastructure.adapter.in.web.openapi.model.BancoResponse;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.ZoneOffset;
import java.util.Optional;

/**
 * Anti-corruption layer da entrada: converte o contrato HTTP (DTOs gerados)
 * em tipos do domínio e vice-versa. O domínio não conhece esses DTOs.
 */
@Component
public class AtendimentoWebMapper {

	public DadosCliente toDomain(AtendimentoRequest request) {
		return new DadosCliente(
				new Cpf(request.getCpf()),
				request.getNome(),
				request.getDataNascimento(),
				request.getTelefone(),
				request.getEmail());
	}

	public AtendimentoResponse toResponse(Atendimento atendimento) {
		return new AtendimentoResponse(
				atendimento.id().valor(),
				atendimento.bancos().stream().map(this::toResponse).toList());
	}

	private BancoResponse toResponse(Banco banco) {
		return new BancoResponse(
				banco.id().valor(),
				banco.nome(),
				toResponse(banco.autorizacao()));
	}

	private AutorizacaoResponse toResponse(TipoAutorizacao autorizacao) {
		var response = new AutorizacaoResponse(toTipo(autorizacao), autorizacao.instrucao());
		switch (autorizacao) {
			case TipoAutorizacao.Otp otp -> {
				response.setReenvioPermitido(otp.reenvioPermitido());
				response.setExpiraEm(Optional.ofNullable(otp.expiraEm())
						.map(expiraEm -> expiraEm.atOffset(ZoneOffset.UTC))
						.orElse(null));
			}
			case TipoAutorizacao.Link link -> response.setUrl(toUri(link.url()));
			case TipoAutorizacao.WhatsApp whatsApp -> response.setReferencia(whatsApp.referencia());
			case TipoAutorizacao.Nenhuma ignored -> {
				// sem campos adicionais
			}
			case TipoAutorizacao.Desconhecido ignored -> {
				// o contrato público não expõe o tipo original do parceiro
			}
		}
		return response;
	}

	private AutorizacaoResponse.TipoEnum toTipo(TipoAutorizacao autorizacao) {
		return switch (autorizacao) {
			case TipoAutorizacao.Otp ignored -> AutorizacaoResponse.TipoEnum.OTP;
			case TipoAutorizacao.Link ignored -> AutorizacaoResponse.TipoEnum.LINK;
			case TipoAutorizacao.WhatsApp ignored -> AutorizacaoResponse.TipoEnum.WHATSAPP;
			case TipoAutorizacao.Nenhuma ignored -> AutorizacaoResponse.TipoEnum.NENHUMA;
			case TipoAutorizacao.Desconhecido ignored -> AutorizacaoResponse.TipoEnum.DESCONHECIDO;
		};
	}

	private URI toUri(String url) {
		return url == null || url.isBlank() ? null : URI.create(url);
	}
}
