package com.estudo.consignado.infrastructure.config;

import com.estudo.consignado.application.port.in.AutorizarBancoUseCase;
import com.estudo.consignado.application.port.in.ConsultarOfertasUseCase;
import com.estudo.consignado.application.port.in.IniciarAtendimentoUseCase;
import com.estudo.consignado.application.port.in.IniciarAutorizacaoUseCase;
import com.estudo.consignado.application.port.out.HiperbanPort;
import com.estudo.consignado.application.service.AutorizarBancoService;
import com.estudo.consignado.application.service.ConsultarOfertasService;
import com.estudo.consignado.application.service.IniciarAtendimentoService;
import com.estudo.consignado.application.service.IniciarAutorizacaoService;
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

	@Bean
	IniciarAutorizacaoUseCase iniciarAutorizacaoUseCase(HiperbanPort hiperbanPort) {
		return new IniciarAutorizacaoService(hiperbanPort);
	}

	@Bean
	AutorizarBancoUseCase autorizarBancoUseCase(HiperbanPort hiperbanPort) {
		return new AutorizarBancoService(hiperbanPort);
	}

	@Bean
	ConsultarOfertasUseCase consultarOfertasUseCase(HiperbanPort hiperbanPort) {
		return new ConsultarOfertasService(hiperbanPort);
	}
}
