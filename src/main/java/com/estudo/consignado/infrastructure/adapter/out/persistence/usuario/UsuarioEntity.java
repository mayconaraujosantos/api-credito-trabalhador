package com.estudo.consignado.infrastructure.adapter.out.persistence.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Mapeamento JPA do usuário autenticável.
 *
 * <p>As roles são persistidas como uma lista separada por vírgula. O conjunto é
 * pequeno e estável; normalizar em tabela própria não traz ganho nesta slice.</p>
 */
@Entity
@Table(name = "usuarios")
public class UsuarioEntity {

	@Id
	private UUID id;

	@Column(nullable = false, unique = true, length = 150)
	private String username;

	@Column(name = "senha_hash", nullable = false, length = 100)
	private String senhaHash;

	@Column(nullable = false, length = 255)
	private String roles;

	@Column(nullable = false)
	private boolean ativo;

	protected UsuarioEntity() {
	}

	UsuarioEntity(UUID id) {
		this.id = id;
	}

	UsuarioEntity(UUID id, String username, String senhaHash, String roles, boolean ativo) {
		this.id = id;
		this.username = username;
		this.senhaHash = senhaHash;
		this.roles = roles;
		this.ativo = ativo;
	}

	public UUID getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public void setSenhaHash(String senhaHash) {
		this.senhaHash = senhaHash;
	}

	public String getRoles() {
		return roles;
	}

	public void setRoles(String roles) {
		this.roles = roles;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}
}
