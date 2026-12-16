package com.ifrn.calls.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record Error(LocalDateTime timestamp, int status, String mensagem, String caminho) {
    }

    private Error error(int status, String message, HttpServletRequest request) {
        return new Error(LocalDateTime.now(), status, message, request.getRequestURI());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Error> notFound(RecursoNaoEncontradoException exception,
                                          HttpServletRequest request) {
        return ResponseEntity.status(404)
                .body(error(404, exception.getMessage(), request));
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Error> conflict(RegraNegocioException exception,
                                          HttpServletRequest request) {
        return ResponseEntity.status(409)
                .body(error(409, exception.getMessage(), request));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Error> unauthorized(AuthenticationException exception,
                                               HttpServletRequest request) {
        return ResponseEntity.status(401).body(error(401, "Credenciais inválidas", request));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Error> forbidden(AccessDeniedException exception,
                                            HttpServletRequest request) {
        return ResponseEntity.status(403).body(error(403, "Acesso negado", request));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Error> concurrentUpdate(ObjectOptimisticLockingFailureException exception,
                                                    HttpServletRequest request) {
        return ResponseEntity.status(409)
                .body(error(409, "Chamado foi alterado por outra requisição", request));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ResponseEntity<Error> badRequest(Exception exception, HttpServletRequest request) {
        String message = exception instanceof MethodArgumentNotValidException validation
                ? validation.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "))
                : exception.getMessage();
        return ResponseEntity.badRequest().body(error(400, message, request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Error> invalidJson(HttpMessageNotReadableException exception,
                                              HttpServletRequest request) {
        return ResponseEntity.badRequest().body(error(400, "Corpo JSON inválido", request));
    }
}
