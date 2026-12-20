package dev.matheus.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<String> mensagens = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .toList();

        ErroResponse erro = new ErroResponse(LocalDateTime.now(), status.value(), "Erro de validação", mensagens);
        return new ResponseEntity<Object>(erro, headers, status);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex,
                                                             Object body,
                                                             HttpHeaders headers,
                                                             HttpStatusCode statusCode,
                                                             WebRequest request) {
        String motivo = HttpStatus.valueOf(statusCode.value()).getReasonPhrase();
        String detalhe = (body instanceof ProblemDetail pd && pd.getDetail() != null) ? pd.getDetail() : motivo;

        ErroResponse erro = new ErroResponse(LocalDateTime.now(), statusCode.value(), motivo, List.of(detalhe));
        return new ResponseEntity<Object>(erro, headers, statusCode);
    }



    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> tratarRegraNegocio(RegraNegocioException ex) {
        return resposta(HttpStatus.BAD_REQUEST, "Erro de regra de negócio", List.of(ex.getMessage()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, "Recurso não encontrado", List.of(ex.getMessage()));
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> tratarConflito(ConflitoException ex) {
        return resposta(HttpStatus.CONFLICT, "Conflito", List.of(ex.getMessage()));
    }

    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErroResponse> tratarConcorrencia(Exception ex) {
        log.warn("Conflito de concorrência/integridade: {}", ex.getMessage());
        return resposta(HttpStatus.CONFLICT, "Conflito",
                List.of("O registro foi alterado por outra operação. Tente novamente."));
    }

    @ExceptionHandler(ServicoExternoException.class)
    public ResponseEntity<ErroResponse> tratarServicoExterno(ServicoExternoException ex) {
        log.error("Falha em serviço externo", ex);
        return resposta(HttpStatus.BAD_GATEWAY, "Serviço externo indisponível", List.of(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                List.of("Ocorreu um erro inesperado. Tente novamente mais tarde."));
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String erro, List<String> mensagens) {
        return ResponseEntity.status(status)
                .body(new ErroResponse(LocalDateTime.now(), status.value(), erro, mensagens));
    }
}