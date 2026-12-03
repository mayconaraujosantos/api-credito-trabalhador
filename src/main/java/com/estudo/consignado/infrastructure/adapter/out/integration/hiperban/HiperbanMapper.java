package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.Banco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.TipoAutorizacao;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.AutorizacaoPayload;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.BancoDisponivelPayload;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAtendimentoRequest;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAtendimentoResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Anti-corruption layer: traduz o contrato da Hiperban para tipos do domínio.
 * Nenhum DTO do parceiro sai deste pacote.
 */
@Component
public class HiperbanMapper {

	public IniciarAtendimentoRequest toRequest(DadosCliente cliente) {
		Objects.requireNonNull(cliente, "cliente é obrigatório");
		var payload = new IniciarAtendimentoRequest.ClientePayload(
				cliente.cpf().valor(),
				cliente.nome(),
				cliente.dataNascimento(),
				cliente.telefone(),
				cliente.email());
		return new IniciarAtendimentoRequest(payload);
	}

	public Atendimento toDomain(IniciarAtendimentoResponse response) {
		List<Banco> bancos = Optional.ofNullable(response.bancos()).orElseGet(List::of).stream()
				.map(this::toBanco)
				.toList();
		return new Atendimento(new AtendimentoId(response.atendimentoId()), bancos);
	}

	private Banco toBanco(BancoDisponivelPayload payload) {
		return new Banco(
				new BancoId(payload.bancoId()),
				payload.nome(),
				toTipoAutorizacao(payload.autorizacao()));
	}

	private TipoAutorizacao toTipoAutorizacao(AutorizacaoPayload autorizacao) {
		if (autorizacao == null) {
			return TipoAutorizacao.from(null, null, null, null, null, null);
		}
		return TipoAutorizacao.from(
				autorizacao.tipo(),
				autorizacao.instrucao(),
				autorizacao.url(),
				autorizacao.referencia(),
				autorizacao.reenvioPermitido(),
				autorizacao.expiraEm());
	}
}
