package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.exception.IntegracaoIndisponivelException;
import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.AtendimentoId;
import com.estudo.consignado.domain.model.AutorizacaoBanco;
import com.estudo.consignado.domain.model.BancoId;
import com.estudo.consignado.domain.model.CodigoOtp;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.domain.model.OfertasBanco;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.AutorizarBancoRequest;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.HiperbanClient;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAtendimentoResponse;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAutorizacaoResponse;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.OfertasBancoResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Adapter de saída da porta {@link HiperbanPort}.
 *
 * <p>Converte as duas falhas do contrato em exceções distintas:</p>
 * <ul>
 *   <li>HTTP 200 + {@code success:false} → {@link IntegracaoRecusadaException} (negócio);</li>
 *   <li>timeout, 4xx/5xx ou resposta fora do contrato → {@link IntegracaoIndisponivelException} (técnica).</li>
 * </ul>
 */
@Component
public class HiperbanAdapter implements HiperbanPort {

	private final HiperbanClient client;
	private final HiperbanMapper mapper;

	public HiperbanAdapter(HiperbanClient client, HiperbanMapper mapper) {
		this.client = Objects.requireNonNull(client, "client é obrigatório");
		this.mapper = Objects.requireNonNull(mapper, "mapper é obrigatório");
	}

	@Override
	public Atendimento iniciarAtendimento(DadosCliente cliente) {
		IniciarAtendimentoResponse response = executar(
				() -> client.iniciarAtendimento(mapper.toRequest(cliente)));
		verificarSucesso(response.success(), response.errorCode(), response.error());
		return traduzir(() -> mapper.toDomain(response));
	}

	@Override
	public AutorizacaoBanco iniciarAutorizacao(AtendimentoId atendimentoId, BancoId bancoId) {
		IniciarAutorizacaoResponse response = executar(
				() -> client.iniciarAutorizacao(atendimentoId.valor(), bancoId.valor()));
		verificarSucesso(response.success(), response.errorCode(), response.error());
		return traduzir(() -> mapper.toAutorizacaoBanco(response));
	}

	@Override
	public OfertasBanco autorizar(AtendimentoId atendimentoId, BancoId bancoId, CodigoOtp codigo) {
		OfertasBancoResponse response = executar(() -> client.autorizar(
				atendimentoId.valor(), bancoId.valor(), new AutorizarBancoRequest(codigo.valor())));
		verificarSucesso(response.success(), response.errorCode(), response.error());
		return traduzir(() -> mapper.toOfertasBanco(response));
	}

	@Override
	public OfertasBanco consultarBanco(AtendimentoId atendimentoId, BancoId bancoId) {
		OfertasBancoResponse response = executar(
				() -> client.consultarBanco(atendimentoId.valor(), bancoId.valor()));
		verificarSucesso(response.success(), response.errorCode(), response.error());
		return traduzir(() -> mapper.toOfertasBanco(response));
	}

	private <T> T executar(Supplier<T> chamada) {
		T response;
		try {
			response = chamada.get();
		}
		catch (RestClientException ex) {
			throw new IntegracaoIndisponivelException("Falha ao comunicar com a Hiperban", ex);
		}
		if (response == null) {
			throw new IntegracaoIndisponivelException("Hiperban retornou resposta vazia", null);
		}
		return response;
	}

	private void verificarSucesso(@Nullable Boolean success, @Nullable String errorCode, @Nullable String error) {
		if (!Boolean.TRUE.equals(success)) {
			throw new IntegracaoRecusadaException(
					Optional.ofNullable(errorCode).orElse("ERRO_DESCONHECIDO"), error);
		}
	}

	private <T> T traduzir(Supplier<T> traducao) {
		try {
			return traducao.get();
		}
		catch (RuntimeException ex) {
			throw new IntegracaoIndisponivelException("Resposta da Hiperban fora do contrato", ex);
		}
	}
}
