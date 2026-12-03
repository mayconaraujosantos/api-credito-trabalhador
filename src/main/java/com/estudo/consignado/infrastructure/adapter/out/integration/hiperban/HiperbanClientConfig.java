package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban;

import com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client.HiperbanClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.net.http.HttpClient;

/**
 * Monta o client HTTP da Hiperban com o {@link RestClient} (virtual threads
 * friendly) e autenticação por API key no header {@code Authorization}.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(HiperbanProperties.class)
public class HiperbanClientConfig {

	@Bean
	HiperbanClient hiperbanClient(HiperbanProperties properties) {
		HttpClient httpClient = HttpClient.newBuilder()
				.version(HttpClient.Version.HTTP_1_1)
				.connectTimeout(properties.connectTimeout())
				.build();

		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		requestFactory.setReadTimeout(properties.readTimeout());

		RestClient restClient = RestClient.builder()
				.baseUrl(properties.baseUrl().toString())
				.requestFactory(requestFactory)
				.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
				.build();

		return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
				.build()
				.createClient(HiperbanClient.class);
	}
}
