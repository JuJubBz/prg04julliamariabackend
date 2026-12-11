package br.com.ifba.infrastructure.exception;

import jakarta.validation.ConstraintViolationException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Tratamento global de exceções: converte os erros da API em JSON padronizado
 * ({@link ApiErrorResponse}).
 *
 * <p>Estender {@link ResponseEntityExceptionHandler} faz com que os erros do próprio
 * Spring (JSON malformado, parâmetro ausente ou com tipo errado...) também usem esse formato.</p>
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    /** Envia o stack trace na resposta apenas se {@code server.error.include-exception=true}. */
    @Value("${server.error.include-exception:false}")
    private boolean printStackTrace;

    /**
     * Regras de negócio. O status vem da própria exceção:
     * {@link BusinessException} 400, {@link NotFoundException} 404, {@link ConflictException} 409,
     * {@link UnauthorizedException} 401 e {@link ForbiddenException} 403.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Object> handleBusinessException(final BusinessException businessException) {
        logger.warn(businessException.getMessage());
        return construirMensagemDeErro(businessException, businessException.getMessage(), businessException.getStatus());
    }

    /**
     * Falha nas validações dos DTOs ({@code @Valid} + anotações do Bean Validation) → 400.
     * Sobrescreve o tratamento padrão do Spring e devolve todos os campos inválidos na
     * lista {@code erros}, cada um no formato "campo: mensagem".
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException exception,
            final HttpHeaders headers,
            final HttpStatusCode status,
            final WebRequest request) {

        List<String> erros = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": "
                        + Objects.requireNonNullElse(error.getDefaultMessage(), "valor inválido"))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(), "Cheque o(s) campo(s) com erro(s).", Instant.now(), null, erros));
    }

    /**
     * Demais erros tratados pelo Spring (JSON malformado, parâmetro ausente ou com
     * tipo errado, método não suportado...). Mantém o status do Spring e o formato da API.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            final Exception exception,
            final Object body,
            final HttpHeaders headers,
            final HttpStatusCode statusCode,
            final WebRequest request) {

        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        String mensagem = status == HttpStatus.BAD_REQUEST
                ? "O corpo ou os parâmetros da requisição são inválidos."
                : status.getReasonPhrase();
        return construirMensagemDeErro(exception, mensagem, status);
    }

    /**
     * Violação de validação fora do corpo da requisição → 400.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(final ConstraintViolationException exception) {
        return construirMensagemDeErro(exception,
                "O corpo ou os parâmetros da requisição são inválidos.", HttpStatus.BAD_REQUEST);
    }

    /**
     * Violação de restrição do banco → 409. Ocorre com dados únicos duplicados ou ao excluir
     * um registro que ainda é referenciado por outro (ex.: álbum com avaliações).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(final DataIntegrityViolationException exception) {
        logger.warn("Violação de integridade: " + exception.getMostSpecificCause().getMessage());
        return construirMensagemDeErro(exception,
                "Operação não permitida: o registro está duplicado ou vinculado a outros cadastros.",
                HttpStatus.CONFLICT);
    }

    /**
     * Qualquer outro erro inesperado → 500, sem expor detalhes internos ao cliente.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAllUncaughtException(final Exception exception) {
        logger.error("Erro inesperado", exception);
        return construirMensagemDeErro(exception,
                "Ocorreu um erro inesperado no servidor.", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Monta a resposta de erro. Reutilizado por todos os handlers da classe.
     *
     * @param exception exceção capturada.
     * @param mensagem  mensagem enviada ao cliente.
     * @param status    status HTTP da resposta.
     * @return resposta com o {@link ApiErrorResponse} no corpo.
     */
    private ResponseEntity<Object> construirMensagemDeErro(
            final Exception exception, final String mensagem, final HttpStatus status) {

        String stackTrace = null;
        if (this.printStackTrace) {
            StringWriter writer = new StringWriter();
            exception.printStackTrace(new PrintWriter(writer));
            stackTrace = writer.toString();
        }
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(status.value(), mensagem, Instant.now(), stackTrace));
    }
}
