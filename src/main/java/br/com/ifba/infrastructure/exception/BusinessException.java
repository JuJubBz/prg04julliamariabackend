package br.com.ifba.infrastructure.exception;

import java.io.Serial;
import org.springframework.http.HttpStatus;

/**
 * Exceção para violações de regras de negócio. Retorna HTTP 400 (Bad Request).
 *
 * <p>As subclasses representam os outros casos de negócio da API
 * (404, 409, 401 e 403); o {@link ApiExceptionHandler} usa {@link #getStatus()}
 * para montar a resposta.</p>
 */
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public BusinessException() {
        super();
    }

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public BusinessException(final String message) {
        super(message);
    }

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     * @param cause   causa original.
     */
    public BusinessException(final String message, final Throwable cause) {
        super(message, cause);
    }

    /**
     * @return status HTTP da resposta de erro.
     */
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
