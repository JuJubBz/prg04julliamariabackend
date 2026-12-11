package br.com.ifba.infrastructure.exception;

import java.io.Serial;
import org.springframework.http.HttpStatus;

/**
 * Exceção para recursos inexistentes (ex.: ID não encontrado). Retorna HTTP 404.
 */
public class NotFoundException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public NotFoundException(final String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
