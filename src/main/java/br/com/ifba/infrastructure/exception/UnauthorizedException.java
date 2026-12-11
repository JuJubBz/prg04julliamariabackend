package br.com.ifba.infrastructure.exception;

import java.io.Serial;
import org.springframework.http.HttpStatus;

/**
 * Exceção para credenciais inválidas ou usuário autenticado inexistente. Retorna HTTP 401.
 */
public class UnauthorizedException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public UnauthorizedException(final String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.UNAUTHORIZED;
    }
}
