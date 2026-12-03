package com.estudo.consignado.infrastructure.config;

import com.estudo.consignado.application.port.in.IniciarAtendimentoUseCase;
import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.application.service.IniciarAtendimentoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Liga os casos de uso (Java puro) às portas implementadas pelos adapters.
 * A camada {@code application} não conhece Spring: o wiring fica aqui.
 */
@Configuration(proxyBeanMethods = false)
public class ApplicationConfig {

	@Bean
	IniciarAtendimentoUseCase iniciarAtendimentoUseCase(HiperbanPort hiperbanPort) {
		return new IniciarAtendimentoService(hiperbanPort);
	}
}
