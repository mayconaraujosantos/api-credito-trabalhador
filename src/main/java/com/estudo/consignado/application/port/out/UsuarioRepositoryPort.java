package com.estudo.consignado.application.port.out;

import com.estudo.consignado.domain.model.Usuario;

import java.util.Optional;

/**
 * Porta de saída para o cadastro de usuários autenticáveis.
 * A implementação (JPA) fica na infraestrutura.
 */
public interface UsuarioRepositoryPort {

	Optional<Usuario> buscarPorUsername(String username);

	void salvar(Usuario usuario);
}
