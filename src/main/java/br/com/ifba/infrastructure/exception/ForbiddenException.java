package br.com.ifba.infrastructure.exception;

import java.io.Serial;
import org.springframework.http.HttpStatus;

/**
 * Exceção para operações que o usuário autenticado não pode fazer (ex.: alterar dados de outra pessoa). Retorna HTTP 403.
 */
public class ForbiddenException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public ForbiddenException(final String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.FORBIDDEN;
    }
}
