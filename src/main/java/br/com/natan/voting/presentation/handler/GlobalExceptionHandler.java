package br.com.natan.voting.presentation.handler;

import br.com.natan.voting.domain.exception.BusinessException;
import br.com.natan.voting.presentation.dto.ErrorResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.Objects;

import static java.text.MessageFormat.format;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * Manipulador global de exceções para os controladores REST.
 * <p>
 * Converte exceções de domínio, validação e persistência em respostas padronizadas
 * no formato {@link ErrorResponseDTO}, contendo mensagem, timestamp, status HTTP,
 * caminho de requisição e tipo de erro.
 * </p>
 * <p>
 * Escopo: todos os controllers anotados com {@code @RestController}.
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata violações de regras de negócio lançadas pela aplicação.
     *
     * <p><strong>HTTP</strong>: retorna {@code 400 Bad Request}.</p>
     *
     * @param e       exceção de regra de negócio lançada.
     * @param request contexto da requisição atual, usado para extrair o path.
     * @return {@link ResponseEntity} com o corpo {@link ErrorResponseDTO} e status {@link HttpStatus#BAD_REQUEST}.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponseDTO> businessExceptionHandler(BusinessException e, WebRequest request) {
        final HttpStatus badRequest = BAD_REQUEST;
        return new ResponseEntity<>(
                ErrorResponseDTO.builder()
                        .message(e.getMessage())
                        .timestamp(LocalDateTime.now())
                        .status(badRequest.value())
                        .path(((ServletWebRequest) request).getRequest().getServletPath())
                        .error(e.getClass().getSimpleName())
                        .build(),
                new LinkedMultiValueMap<>(),
                badRequest
        );
    }

    /**
     * Trata situações em que um recurso solicitado não foi encontrado no repositório.
     *
     * <p><strong>HTTP</strong>: retorna {@code 404 Not Found}.</p>
     *
     * @param e       exceção de não encontrado (JPA).
     * @param request contexto da requisição atual, usado para extrair o path.
     * @return {@link ResponseEntity} com o corpo {@link ErrorResponseDTO} e status {@link HttpStatus#NOT_FOUND}.
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Object> entityNotFoundExceptionHandler(EntityNotFoundException e, WebRequest request) {
        final HttpStatus notFound = NOT_FOUND;
        return new ResponseEntity<>(
                ErrorResponseDTO.builder()
                        .message(e.getMessage())
                        .timestamp(LocalDateTime.now())
                        .status(notFound.value())
                        .path(((ServletWebRequest) request).getRequest().getServletPath())
                        .error(e.getClass().getSimpleName())
                        .build(),
                new HttpHeaders(),
                notFound
        );
    }

    /**
     * Trata erros de validação de argumentos de métodos (bean validation) em requisições.
     *
     * <p>
     * Caso exista um {@link FieldError} principal, a mensagem é formatada como
     * {@code "O campo {field} {defaultMessage}"}. Caso contrário, utiliza-se a mensagem da exceção.
     * </p>
     * <p><strong>HTTP</strong>: retorna {@code 400 Bad Request}.</p>
     *
     * @param e       exceção lançada quando a validação de {@code @Valid} falha.
     * @param request contexto da requisição atual, usado para extrair o path.
     * @return {@link ResponseEntity} com o corpo {@link ErrorResponseDTO} e status {@link HttpStatus#BAD_REQUEST}.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> constraintViolationException(MethodArgumentNotValidException e, WebRequest request) {
        final FieldError fieldError = e.getBindingResult().getFieldError();
        final HttpStatus badRequest = BAD_REQUEST;
        return new ResponseEntity<>(
                ErrorResponseDTO.builder()
                        .message(Objects.nonNull(fieldError)
                                ? format("O campo {0} {1}", fieldError.getField(), fieldError.getDefaultMessage())
                                : e.getMessage()
                        )
                        .timestamp(LocalDateTime.now())
                        .status(badRequest.value())
                        .path(((ServletWebRequest) request).getRequest().getServletPath())
                        .error(e.getClass().getSimpleName())
                        .build(),
                new HttpHeaders(),
                badRequest
        );
    }
}
