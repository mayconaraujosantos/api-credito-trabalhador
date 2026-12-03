package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.Banco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.Dinheiro;
import com.estudo.consignado.domain.model.Oferta;
import com.estudo.consignado.domain.model.OfertaId;
import com.estudo.consignado.domain.model.OfertasBanco;
import com.estudo.consignado.domain.model.StatusAutorizacao;
import com.estudo.consignado.domain.model.TipoAutorizacao;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.AutorizacaoPayload;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.BancoDisponivelPayload;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAtendimentoRequest;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAtendimentoResponse;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAutorizacaoResponse;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.OfertaPayload;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.OfertasBancoResponse;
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

	public AutorizacaoBanco toAutorizacaoBanco(IniciarAutorizacaoResponse response) {
		return new AutorizacaoBanco(
				new BancoId(response.bancoId()),
				toTipoAutorizacao(response.autorizacao()));
	}

	public OfertasBanco toOfertasBanco(OfertasBancoResponse response) {
		List<Oferta> ofertas = Optional.ofNullable(response.ofertas()).orElseGet(List::of).stream()
				.map(this::toOferta)
				.toList();
		return new OfertasBanco(
				new BancoId(response.bancoId()),
				StatusAutorizacao.from(response.statusAutorizacao()),
				ofertas);
	}

	private Banco toBanco(BancoDisponivelPayload payload) {
		return new Banco(
				new BancoId(payload.bancoId()),
				payload.nome(),
				toTipoAutorizacao(payload.autorizacao()));
	}

	private Oferta toOferta(OfertaPayload payload) {
		return new Oferta(
				new OfertaId(payload.ofertaId()),
				new Dinheiro(payload.valorLiberado()),
				new Dinheiro(payload.valorParcela()),
				payload.prazoMeses(),
				payload.taxaJurosMensal(),
				payload.cetAnual());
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
