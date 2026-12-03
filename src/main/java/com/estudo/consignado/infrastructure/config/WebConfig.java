package com.estudo.consignado.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Aplica o prefixo versionado do contrato ({@code /api/v1}) a todos os
 * controllers da aplicação. O YAML declara o servidor com esse path, então
 * essa configuração mantém a URL pública igual à documentada.
 */
@Configuration(proxyBeanMethods = false)
public class WebConfig implements WebMvcConfigurer {

	public static final String API_PREFIX = "/api/v1";

	@Override
	public void configurePathMatch(PathMatchConfigurer configurer) {
		configurer.addPathPrefix(API_PREFIX,
				HandlerTypePredicate.forBasePackage("com.estudo.consignado.infrastructure.adapter.in.web")
						.and(HandlerTypePredicate.forAnnotation(RestController.class)));
	}
}
