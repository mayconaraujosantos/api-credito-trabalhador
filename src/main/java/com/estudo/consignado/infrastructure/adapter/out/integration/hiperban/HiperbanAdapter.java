package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.domain.exception.IntegracaoIndisponivelException;
import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.DadosCliente;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.HiperbanClient;
import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.IniciarAtendimentoResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.Objects;
import java.util.Optional;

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
		IniciarAtendimentoResponse response;
		try {
			response = client.iniciarAtendimento(mapper.toRequest(cliente));
		} catch (RestClientException ex) {
			throw new IntegracaoIndisponivelException("Falha ao comunicar com a Hiperban", ex);
		}

		if (response == null) {
			throw new IntegracaoIndisponivelException("Hiperban retornou resposta vazia", null);
		}
		if (!Boolean.TRUE.equals(response.success())) {
			throw new IntegracaoRecusadaException(
					Optional.ofNullable(response.errorCode()).orElse("ERRO_DESCONHECIDO"),
					response.error());
		}
		try {
			return mapper.toDomain(response);
		} catch (RuntimeException ex) {
			throw new IntegracaoIndisponivelException("Resposta da Hiperban fora do contrato", ex);
		}
	}
}
