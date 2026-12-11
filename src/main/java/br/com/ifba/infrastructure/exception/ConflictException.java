package br.com.ifba.infrastructure.exception;

import java.io.Serial;
import org.springframework.http.HttpStatus;

/**
 * Exceção para dados duplicados (ex.: nome ou e-mail já cadastrado, voto repetido). Retorna HTTP 409.
 */
public class ConflictException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public ConflictException(final String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
