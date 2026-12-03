package com.estudo.consignado.infrastructure.adapter.out.persistence.usuario;

import com.estudo.consignado.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class UsuarioPersistenceAdapterTest {

	@Mock
	private UsuarioJpaRepository repository;

	private UsuarioPersistenceAdapter adapter;

	@BeforeEach
	void setUp() {
		adapter = new UsuarioPersistenceAdapter(repository);
	}

	@Test
	@DisplayName("converte a entidade em usuário de domínio, separando as roles")
	void buscaPorUsername() {
		var entity = new UsuarioEntity(UUID.randomUUID(), "12345678901", "$2a$hash",
				"TRABALHADOR,ANALISTA", true);
		given(repository.findByUsername("12345678901")).willReturn(Optional.of(entity));

		Optional<Usuario> usuario = adapter.buscarPorUsername("12345678901");

		assertThat(usuario).contains(new Usuario("12345678901", "$2a$hash",
				Set.of("TRABALHADOR", "ANALISTA"), true));
	}

	@Test
	@DisplayName("devolve vazio quando o usuário não existe")
	void usuarioInexistente() {
		given(repository.findByUsername("999")).willReturn(Optional.empty());

		assertThat(adapter.buscarPorUsername("999")).isEmpty();
	}

	@Test
	@DisplayName("salva o usuário de domínio como entidade, gerando id")
	void salva() {
		given(repository.findByUsername("12345678901")).willReturn(Optional.empty());

		adapter.salvar(new Usuario("12345678901", "$2a$hash", Set.of("TRABALHADOR"), true));

		ArgumentCaptor<UsuarioEntity> captor = ArgumentCaptor.forClass(UsuarioEntity.class);
		then(repository).should().save(captor.capture());
		UsuarioEntity salvo = captor.getValue();
		assertThat(salvo.getId()).isNotNull();
		assertThat(salvo.getUsername()).isEqualTo("12345678901");
		assertThat(salvo.getSenhaHash()).isEqualTo("$2a$hash");
		assertThat(salvo.getRoles()).isEqualTo("TRABALHADOR");
		assertThat(salvo.isAtivo()).isTrue();
	}

	@Test
	@DisplayName("atualiza a entidade existente ao salvar o mesmo username")
	void atualizaExistente() {
		var existente = new UsuarioEntity(UUID.randomUUID(), "12345678901", "$2a$antigo",
				"TRABALHADOR", false);
		given(repository.findByUsername("12345678901")).willReturn(Optional.of(existente));

		adapter.salvar(new Usuario("12345678901", "$2a$novo", Set.of("ANALISTA"), true));

		assertThat(existente.getId()).isNotNull();
		assertThat(existente.getSenhaHash()).isEqualTo("$2a$novo");
		assertThat(existente.getRoles()).isEqualTo("ANALISTA");
		assertThat(existente.isAtivo()).isTrue();
		then(repository).should().save(existente);
	}
}
