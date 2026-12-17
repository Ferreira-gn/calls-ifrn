package com.ifrn.calls.exception;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Error> dataConflict(DataIntegrityViolationException exception,
                                               HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error(409, "Conflito de integridade dos dados", request));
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Error> validation(MethodArgumentNotValidException exception,
                                             HttpServletRequest request) {
        String message = exception.getBindingResult().getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
        if (message.isBlank()) {
            message = "Dados inválidos";
        }
        return ResponseEntity.badRequest().body(error(400, message, request));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Error> binding(BindException exception, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(error(400, "Parâmetros inválidos", request));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Error> typeMismatch(MethodArgumentTypeMismatchException exception,
                                               HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(error(400, "Parâmetro inválido: " + exception.getName(), request));
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<Error> invalidSort(PropertyReferenceException exception,
                                              HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(error(400, "Campo de ordenação inválido: " + exception.getPropertyName(), request));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Error> missingParameter(MissingServletRequestParameterException exception,
                                                   HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(error(400, "Parâmetro obrigatório ausente: " + exception.getParameterName(), request));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Error> constraintViolation(ConstraintViolationException exception,
                                                      HttpServletRequest request) {
        return ResponseEntity.badRequest().body(error(400, "Parâmetros inválidos", request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Error> invalidJson(HttpMessageNotReadableException exception,
                                              HttpServletRequest request) {
        return ResponseEntity.badRequest().body(error(400, "Corpo JSON inválido", request));
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<Error> routeNotFound(Exception exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(error(404, "Rota não encontrada", request));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Error> methodNotAllowed(HttpRequestMethodNotSupportedException exception,
                                                   HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(exception.getHeaders())
                .body(error(405, "Método HTTP não permitido para esta rota", request));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Error> unsupportedMediaType(HttpMediaTypeNotSupportedException exception,
                                                       HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .headers(exception.getHeaders())
                .body(error(415, "Tipo de conteúdo não suportado", request));
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Error> unacceptableMediaType(HttpMediaTypeNotAcceptableException exception,
                                                        HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(error(406, "Formato de resposta não disponível", request));
    }
}
