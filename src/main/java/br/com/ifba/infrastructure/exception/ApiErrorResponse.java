package br.com.ifba.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;

/**
 * Formato comum das respostas de erro da API.
 *
 * @param status     código HTTP.
 * @param mensagem   mensagem legível do erro.
 * @param timestamp  momento do erro (UTC).
 * @param stackTrace stack trace, enviado só com {@code server.error.include-exception=true}.
 * @param erros      erros de validação no formato "campo: mensagem" (só em campos inválidos).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(int status, String mensagem, Instant timestamp, String stackTrace,
                               List<String> erros) {

    /** Construtor sem lista de erros de validação. */
    public ApiErrorResponse(int status, String mensagem, Instant timestamp, String stackTrace) {
        this(status, mensagem, timestamp, stackTrace, null);
    }

    /** Construtor sem stack trace (usado também pelo SecurityConfig). */
    public ApiErrorResponse(int status, String mensagem, Instant timestamp) {
        this(status, mensagem, timestamp, null, null);
    }

    public static ApiErrorResponse of(HttpStatus status, String mensagem) {
        return new ApiErrorResponse(status.value(), mensagem, Instant.now());
    }
}
