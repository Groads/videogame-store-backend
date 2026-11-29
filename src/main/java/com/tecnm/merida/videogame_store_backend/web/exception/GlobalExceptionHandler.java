
package com.tecnm.merida.videogame_store_backend.web.exception;

import com.tecnm.merida.videogame_store_backend.domain.dto.ApiError;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.TypeMismatchException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {

        Map<String, String> fieldErrors =
                new LinkedHashMap<>();

        String message;

        if (statusCode.is5xxServerError()) {

            log.error("Unexpected MVC error", ex);

            message = "An unexpected internal error occurred";

        } else if (ex instanceof MethodArgumentNotValidException validation) {

            validation.getBindingResult()
                    .getFieldErrors()
                    .forEach(error ->
                            fieldErrors.putIfAbsent(
                                    error.getField(),
                                    error.getDefaultMessage() != null
                                            ? error.getDefaultMessage()
                                            : "Invalid value"
                            )
                    );

            message = "Request validation failed";

        } else if (ex instanceof HttpMessageNotReadableException) {

            message = "Malformed or invalid JSON request";

        } else if (ex instanceof MissingServletRequestParameterException missing) {

            fieldErrors.put(
                    missing.getParameterName(),
                    "Required parameter is missing"
            );

            message = "Missing required request parameter";

        } else if (ex instanceof TypeMismatchException) {

            message = "Invalid request parameter type";

        } else if (ex instanceof ResponseStatusException responseStatus) {

            message = responseStatus.getReason() != null
                    ? responseStatus.getReason()
                    : "Request could not be completed";

        } else {

            message = defaultMessage(statusCode.value());
        }

        String path = request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : "";

        ApiError error = ApiError.of(
                statusCode.value(),
                message,
                path,
                fieldErrors
        );

        HttpHeaders responseHeaders = new HttpHeaders();

        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);

        if (statusCode.value() == 401) {

            responseHeaders.set(
                    HttpHeaders.WWW_AUTHENTICATE,
                    "Bearer"
            );
        }

        return super.handleExceptionInternal(
                ex,
                error,
                responseHeaders,
                statusCode,
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors =
                new LinkedHashMap<>();

        ex.getConstraintViolations().forEach(violation ->
                fieldErrors.putIfAbsent(
                        violation.getPropertyPath().toString(),
                        violation.getMessage()
                )
        );

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                request,
                fieldErrors
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.CONFLICT,
                "Operation conflicts with existing data",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ApiError> handleLockingFailure(
            PessimisticLockingFailureException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.CONFLICT,
                "Concurrent transaction conflict. Try again.",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(
            AuthenticationException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.UNAUTHORIZED,
                "Authentication required",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.FORBIDDEN,
                "Insufficient permissions",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unexpected API error", ex);

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected internal error occurred",
                request,
                Map.of()
        );
    }

    private ResponseEntity<ApiError> buildError(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> fieldErrors) {

        ApiError error = ApiError.of(
                status.value(),
                message,
                request.getRequestURI(),
                fieldErrors
        );

        ResponseEntity.BodyBuilder response =
                ResponseEntity.status(status)
                        .contentType(MediaType.APPLICATION_JSON);

        if (status == HttpStatus.UNAUTHORIZED) {

            response.header(
                    HttpHeaders.WWW_AUTHENTICATE,
                    "Bearer"
            );
        }

        return response.body(error);
    }

    private String defaultMessage(int status) {

        return switch (status) {
            case 400 -> "Invalid request";
            case 401 -> "Authentication required";
            case 403 -> "Insufficient permissions";
            case 404 -> "Resource not found";
            case 405 -> "HTTP method not supported";
            case 406 -> "Requested response format not supported";
            case 409 -> "Operation conflicts with existing data";
            case 415 -> "Unsupported content type";
            default -> "Request could not be completed";
        };
    }
}

