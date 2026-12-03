package com.estudo.consignado.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.Objects;

public record DadosCliente(
		Cpf cpf,
		String nome,
		LocalDate dataNascimento,
		String telefone,
		@Nullable String email) {

	public DadosCliente {
		Objects.requireNonNull(cpf, "cpf é obrigatório");
		Objects.requireNonNull(nome, "nome é obrigatório");
		Objects.requireNonNull(dataNascimento, "data de nascimento é obrigatória");
		Objects.requireNonNull(telefone, "telefone é obrigatório");
	}
}
