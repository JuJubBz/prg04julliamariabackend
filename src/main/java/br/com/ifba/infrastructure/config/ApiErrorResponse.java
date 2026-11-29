package br.com.ifba.infrastructure.config;

import java.time.Instant;
import org.springframework.http.HttpStatus;

/** Formato comum das respostas de erro da API. */
public record ApiErrorResponse(int status, String mensagem, Instant timestamp) {
    public static ApiErrorResponse of(HttpStatus status, String mensagem) {
        return new ApiErrorResponse(status.value(), mensagem, Instant.now());
    }
}
