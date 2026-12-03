package com.estudo.consignado.infrastructure.adapter.out.integration.hiperban.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

/**
 * Payload de criação de atendimento. O contrato da Hiperban usa snake_case;
 * o CPF e o telefone vão apenas com dígitos.
 */
public record IniciarAtendimentoRequest(ClientePayload cliente) {

	public record ClientePayload(
			String cpf,
			String nome,
			@JsonProperty("data_nascimento") LocalDate dataNascimento,
			String telefone,
			String email) {
	}
}
