package com.bootcamp.urbanbazaar.exception;

import com.bootcamp.urbanbazaar.exception.customException.*;
import com.bootcamp.urbanbazaar.exception.entity.ErrorResponse;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.*;

@ControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler({BadCredentialsException.class,
            HandlerMethodValidationException.class, InvalidCredentialsException.class,
            DisabledException.class, LockedException.class, AccountLockedException.class, InvalidResourceException.class,
            ResourceAlreadyExistsException.class})
    public ResponseEntity<ErrorResponse> handleInvalidRegistrationCredentialExceptions(Exception ex) {
        String logMessage = null;

        if (ex instanceof BadCredentialsException || ex instanceof InvalidCredentialsException) {
            logMessage = "Authentication failed due to invalid credentials.";
        } else if (ex instanceof DisabledException) {
            logMessage = "User account is disabled.";
        } else if (ex instanceof LockedException || ex instanceof AccountLockedException) {
            ErrorResponse errorResponse = new ErrorResponse(
                    HttpStatus.LOCKED.value(),
                    "Your account has been locked due to multiple failed login attempts. Please contact support."
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.LOCKED);
        } else if (ex instanceof ResourceAlreadyExistsException) {
            logMessage = "Attempted to register a resource that already exists.";
        } else if (ex instanceof InvalidResourceException) {
            logMessage = "Provided resource data is invalid.";
        } else if (ex instanceof HandlerMethodValidationException) {
            logMessage = "Validation failed on method arguments.";
        }

        if (logMessage != null) {
            log.warn("{} Message: {}", logMessage, ex.getLocalizedMessage());
        }

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getLocalizedMessage()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(Exception ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String message;

        if (ex instanceof ConstraintViolationException cve) {
            Set<ConstraintViolation<?>> violations = cve.getConstraintViolations();
            message = violations.iterator().next().getMessage();
        } else if (ex instanceof MethodArgumentTypeMismatchException matme) {
            String param = matme.getName();
            String requiredType = matme.getRequiredType() != null ? matme.getRequiredType().getSimpleName() : "unknown";
            message = messageSource.getMessage(
                    "message.error.typeMismatch",
                    new Object[]{param, requiredType},
                    locale
            );
        } else if (ex instanceof MissingServletRequestParameterException msrpe) {
            message = messageSource.getMessage(
                    "message.error.missingParameter",
                    new Object[]{msrpe.getParameterName()},
                    locale
            );
        } else if (ex instanceof IllegalArgumentException iae) {
            try {
                message = messageSource.getMessage(iae.getMessage(), null, locale);
            } catch (NoSuchMessageException e) {
                message = iae.getLocalizedMessage();
            }
        } else {
            message = messageSource.getMessage("message.error.unexpected", null, locale);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("message", message);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(InvalidTokenException ex) {
        log.error("Invalid token: {}", ex.getLocalizedMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                ex.getLocalizedMessage()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.error("Data integrity violation: {}", ex.getLocalizedMessage());
        Locale locale = LocaleContextHolder.getLocale();

        String rootCauseMessage = ex.getRootCause() != null ? ex.getRootCause().getMessage() : "Unknown cause";

        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.CONFLICT.value(),
                messageSource.getMessage(
                        "message.error.dataIntegrity",
                        new Object[]{rootCauseMessage},
                        locale
                ));

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler({ExpiredJwtException.class, SignatureException.class})
    public ResponseEntity<ErrorResponse> handleInvalidToken(Exception ex) {
        log.warn("Invalid token signature found: {}", ex.getLocalizedMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                ex.getLocalizedMessage()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler({UsernameNotFoundException.class, ResourceNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFoundException(Exception ex) {
        ErrorResponse errorResponse = null;
        if (ex instanceof UsernameNotFoundException) {
            errorResponse = new ErrorResponse(
                    HttpStatus.NOT_FOUND.value(),
                    "User not found!"
            );
        } else {
            errorResponse = new ErrorResponse(
                    HttpStatus.NOT_FOUND.value(),
                    ex.getLocalizedMessage()
            );
        }
        log.warn("Resource not found: {}", ex.getLocalizedMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler({JsonMappingException.class, JsonParseException.class})
    public ResponseEntity<ErrorResponse> handleJsonException(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Invalid JSON structure!"
        );
        log.warn("Invalid JSON format: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler({AccessDeniedException.class, ResourceAccessDeniedException.class, UnauthorizedResourceAccessException.class})
    public ResponseEntity<ErrorResponse> handleUnauthorizedValidations(Exception ex) {
        Locale locale = LocaleContextHolder.getLocale();
        log.warn("Access denied: {}", ex.getLocalizedMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                messageSource.getMessage("message.error.forbidden", null, locale)
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    @ExceptionHandler({AuthenticationCredentialsNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleAuthenticationCredentialsNotFound(AuthenticationCredentialsNotFoundException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        log.warn("Authentication credentials not found: {}", ex.getLocalizedMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                messageSource.getMessage("message.error.unauthorized", null, locale)
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(NoResourceFoundException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        log.warn("URL not found: {}", ex.getMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                messageSource.getMessage("message.error.urlNotFound", null, locale)
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleRequestMethodNotSupportException(HttpRequestMethodNotSupportedException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        log.warn("Request method not supported: {}", ex.getMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                messageSource.getMessage("message.error.methodNotAllowed", null, locale)
        );
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodValidations(MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        });

        Map<String, Object> responseMessage = new LinkedHashMap<>();
        responseMessage.put("status", HttpStatus.BAD_REQUEST.value());
        responseMessage.put("errors", fieldErrors);
        log.error("Unhandled exception: {}", ex.getLocalizedMessage());
        return new ResponseEntity<>(responseMessage, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleGenericException(RuntimeException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        log.error("Runtime exception: {}", ex.getLocalizedMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                messageSource.getMessage("message.error.unexpected", null, locale)
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        Locale locale = LocaleContextHolder.getLocale();
        log.error("Exception: {}", ex.getLocalizedMessage());
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                messageSource.getMessage("message.error.unexpected", null, locale)
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
