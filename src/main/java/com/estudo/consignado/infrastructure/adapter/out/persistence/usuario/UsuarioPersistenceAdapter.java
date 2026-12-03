package com.estudo.consignado.infrastructure.adapter.out.persistence.usuario;

import com.estudo.consignado.application.port.out.UsuarioRepositoryPort;
import com.estudo.consignado.domain.model.Usuario;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter JPA da porta {@link UsuarioRepositoryPort}.
 */
@Component
public class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

	private static final String SEPARADOR_ROLES = ",";

	private final UsuarioJpaRepository repository;

	public UsuarioPersistenceAdapter(UsuarioJpaRepository repository) {
		this.repository = Objects.requireNonNull(repository, "repository é obrigatório");
	}

	@Override
	public Optional<Usuario> buscarPorUsername(String username) {
		return repository.findByUsername(username).map(this::toDomain);
	}

	@Override
	public void salvar(Usuario usuario) {
		UsuarioEntity entity = repository.findByUsername(usuario.username())
				.orElseGet(() -> new UsuarioEntity(UUID.randomUUID()));
		entity.setUsername(usuario.username());
		entity.setSenhaHash(usuario.senhaHash());
		entity.setRoles(toRoles(usuario.roles()));
		entity.setAtivo(usuario.ativo());
		repository.save(entity);
	}

	private Usuario toDomain(UsuarioEntity entity) {
		return new Usuario(entity.getUsername(), entity.getSenhaHash(), toRoles(entity.getRoles()), entity.isAtivo());
	}

	private Set<String> toRoles(String roles) {
		if (roles == null || roles.isBlank()) {
			return Set.of();
		}
		return Arrays.stream(roles.split(SEPARADOR_ROLES))
				.map(String::trim)
				.filter(role -> !role.isEmpty())
				.collect(Collectors.toCollection(LinkedHashSet::new));
	}

	private String toRoles(Set<String> roles) {
		return roles.stream().sorted().collect(Collectors.joining(SEPARADOR_ROLES));
	}
}
