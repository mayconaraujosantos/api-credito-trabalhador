package com.estudo.consignado.infrastructure.security;

import com.estudo.consignado.application.port.out.UsuarioRepositoryPort;
import com.estudo.consignado.domain.model.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class UsuarioDetailsServiceTest {

	@Mock
	private UsuarioRepositoryPort usuarios;

	@Test
	@DisplayName("carrega o usuário persistido e converte as roles em ROLE_*")
	void carregaUsuario() {
		given(usuarios.buscarPorUsername("12345678901"))
				.willReturn(Optional.of(new Usuario("12345678901", "$2a$hash",
						Set.of("TRABALHADOR"), true)));

		UserDetails details = new UsuarioDetailsService(usuarios).loadUserByUsername("12345678901");

		assertThat(details.getUsername()).isEqualTo("12345678901");
		assertThat(details.getPassword()).isEqualTo("$2a$hash");
		assertThat(details.getAuthorities()).extracting("authority")
				.containsExactly("ROLE_TRABALHADOR");
		assertThat(details.isEnabled()).isTrue();
	}

	@Test
	@DisplayName("usuário inexistente lança UsernameNotFoundException")
	void usuarioInexistente() {
		given(usuarios.buscarPorUsername("999")).willReturn(Optional.empty());

		assertThatThrownBy(() -> new UsuarioDetailsService(usuarios).loadUserByUsername("999"))
				.isInstanceOf(UsernameNotFoundException.class);
	}

	@Test
	@DisplayName("usuário inativo fica desabilitado")
	void usuarioInativo() {
		given(usuarios.buscarPorUsername("123"))
				.willReturn(Optional.of(new Usuario("123", "$2a$hash", Set.of("TRABALHADOR"), false)));

		assertThat(new UsuarioDetailsService(usuarios).loadUserByUsername("123").isEnabled()).isFalse();
	}
}
