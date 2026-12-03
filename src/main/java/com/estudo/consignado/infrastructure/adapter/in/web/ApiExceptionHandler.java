package com.estudo.consignado.infrastructure.adapter.in.web;

import com.estudo.consignado.domain.exception.IntegracaoIndisponivelException;
import com.estudo.consignado.domain.exception.IntegracaoRecusadaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Traduz exceções para o padrão RFC 9457 ({@code application/problem+json})
 * previsto no contrato.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail requisicaoInvalida(MethodArgumentNotValidException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, "Um ou mais campos estão inválidos.");
		problem.setTitle("Requisição inválida");
		problem.setProperty("erros", errosPorCampo(ex));
		return problem;
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ProblemDetail corpoIlegivel(HttpMessageNotReadableException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, "Corpo da requisição inválido ou malformado.");
		problem.setTitle("Requisição inválida");
		return problem;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	ProblemDetail argumentoInvalido(IllegalArgumentException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST, ex.getMessage());
		problem.setTitle("Requisição inválida");
		return problem;
	}

	@ExceptionHandler(IntegracaoRecusadaException.class)
	ProblemDetail integracaoRecusada(IntegracaoRecusadaException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
		problem.setTitle("Regra de negócio violada");
		problem.setProperty("codigo", ex.codigo());
		return problem;
	}

	@ExceptionHandler(IntegracaoIndisponivelException.class)
	ProblemDetail integracaoIndisponivel(IntegracaoIndisponivelException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_GATEWAY,
				"Não foi possível concluir a operação junto ao banco parceiro.");
		problem.setTitle("Integração indisponível");
		return problem;
	}

	@ExceptionHandler(AuthenticationException.class)
	ProblemDetail credenciaisInvalidas(AuthenticationException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos.");
		problem.setTitle("Não autorizado");
		return problem;
	}

	private Map<String, String> errosPorCampo(MethodArgumentNotValidException ex) {
		return ex.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.toMap(
						FieldError::getField,
						erro -> erro.getDefaultMessage() == null ? "valor inválido" : erro.getDefaultMessage(),
						(primeiro, segundo) -> primeiro,
						LinkedHashMap::new));
	}
}
