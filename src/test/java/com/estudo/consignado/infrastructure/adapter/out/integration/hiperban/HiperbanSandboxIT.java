package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.domain.model.Atendimento;
import com.estudo.consignado.domain.model.Cpf;
import com.estudo.consignado.domain.model.DadosCliente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de contrato contra o sandbox da Hiperban. Roda apenas quando
 * HIPERBAN_API_KEY (hb_test_...) está no ambiente — nunca no CI padrão.
 */
@Tag("sandbox")
@EnabledIfEnvironmentVariable(named = "HIPERBAN_API_KEY", matches = "hb_test_.*")
class HiperbanSandboxIT {

	private static final String BASE_URL_PADRAO =
			"https://txpeuzciifiuahgskftt.supabase.co/functions/v1/clt-public-api";

	@Test
	@DisplayName("inicia atendimento real no sandbox e lista bancos")
	void iniciaAtendimentoNoSandbox() {
		var baseUrl = URI.create(System.getenv().getOrDefault("HIPERBAN_BASE_URL", BASE_URL_PADRAO));
		var properties = new HiperbanProperties(
				baseUrl, System.getenv("HIPERBAN_API_KEY"), Duration.ofSeconds(5), Duration.ofSeconds(20));
		var adapter = new HiperbanAdapter(
				new HiperbanClientConfig().hiperbanClient(properties), new HiperbanMapper());

		Atendimento atendimento = adapter.iniciarAtendimento(new DadosCliente(
				new Cpf("12345678900"), "Fulano de Tal", LocalDate.of(1985, 3, 15), "11987654321", "fulano@email.com"));

		assertThat(atendimento.id().valor()).startsWith("atd_");
		assertThat(atendimento.bancos()).isNotEmpty();
	}
}
