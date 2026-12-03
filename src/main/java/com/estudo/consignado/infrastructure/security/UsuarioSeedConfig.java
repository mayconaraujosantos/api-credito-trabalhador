package com.estudo.consignado.infrastructure.security;

import com.estudo.consignado.application.port.out.UsuarioRepositoryPort;
import com.estudo.consignado.domain.model.Usuario;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

/**
 * Semeia a credencial de desenvolvimento/teste no banco, sem duplicar quando já existe.
 *
 * <p>Fica desligado em produção: lá os usuários são provisionados por processo
 * controlado, e o {@code application-prod.yml} não define {@code security.usuario}.</p>
 */
@Configuration(proxyBeanMethods = false)
@Profile("!prod")
@EnableConfigurationProperties(UsuarioProperties.class)
public class UsuarioSeedConfig {

	@Bean
	ApplicationRunner usuarioSeeder(UsuarioRepositoryPort usuarios, PasswordEncoder passwordEncoder,
			UsuarioProperties properties) {
		return args -> {
			if (usuarios.buscarPorUsername(properties.username()).isPresent()) {
				return;
			}
			usuarios.salvar(new Usuario(
					properties.username(),
					passwordEncoder.encode(properties.password()),
					Set.copyOf(properties.roles()),
					true));
		};
	}
}
