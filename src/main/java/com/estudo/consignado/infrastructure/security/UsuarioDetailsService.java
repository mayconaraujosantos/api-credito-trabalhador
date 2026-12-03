package com.estudo.consignado.infrastructure.security;

import com.estudo.consignado.application.port.out.UsuarioRepositoryPort;
import com.estudo.consignado.domain.model.Usuario;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Implementação de {@link UserDetailsService} apoiada na porta de persistência.
 *
 * <p>Mantém o Spring Security isolado na infraestrutura: o cadastro de usuários
 * é um detalhe do adapter, e o domínio só conhece {@link Usuario}.</p>
 */
@Component
public class UsuarioDetailsService implements UserDetailsService {

	private final UsuarioRepositoryPort usuarios;

	public UsuarioDetailsService(UsuarioRepositoryPort usuarios) {
		this.usuarios = Objects.requireNonNull(usuarios, "usuarios é obrigatório");
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return usuarios.buscarPorUsername(username)
				.map(UsuarioDetailsService::toUserDetails)
				.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username));
	}

	private static UserDetails toUserDetails(Usuario usuario) {
		return User.withUsername(usuario.username())
				.password(usuario.senhaHash())
				.roles(usuario.roles().toArray(String[]::new))
				.disabled(!usuario.ativo())
				.build();
	}
}
