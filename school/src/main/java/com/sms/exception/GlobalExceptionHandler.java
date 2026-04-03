package com.sms.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.sms.dto.ErrorResponse;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // Custom error response structure
    private ResponseEntity<ErrorResponse> buildErrorResponse(String message, HttpStatus status, String path) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .build();
        return new ResponseEntity<>(errorResponse, status);
    }

    // Handle generic Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return buildErrorResponse(
                "An unexpected error occurred. Please try again later.",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request.getDescription(false));
    }

    // Handle RuntimeException
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, WebRequest request) {
        log.error("Runtime error: {}", ex.getMessage(), ex);
        return buildErrorResponse(
                ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                request.getDescription(false));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex, WebRequest request) {
        return buildErrorResponse(
                ex.getMessage(),
                HttpStatus.NOT_FOUND,
                request.getDescription(false));
    }
    
    // Handle validation exceptions (for @Valid annotated objects)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex,
            WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        String errorMessage = errors.entrySet()
                .stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining(", "));

        log.error("Validation error: {}", errorMessage);
        return buildErrorResponse(
                "Validation failed: " + errorMessage,
                HttpStatus.BAD_REQUEST,
                request.getDescription(false));
    }

    // Handle bad credentials (authentication failures)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(BadCredentialsException ex, WebRequest request) {
        log.error("Authentication failed: {}", ex.getMessage());
        return buildErrorResponse(
                "Invalid username or password",
                HttpStatus.UNAUTHORIZED,
                request.getDescription(false));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex,
            WebRequest request) {
        log.error("Data integrity violation: {}", ex.getMessage());

        String message = "Database constraint violation";
        if (ex.getMessage().contains("Duplicate entry") || ex.getMessage().contains("duplicate key")) {
            // message = "Data already exists with the same unique value";
            message = extractDuplicateKeyMessage(ex.getMessage());
        } else if (ex.getMessage().contains("foreign key constraint")) {
            message = "Cannot delete or update because related data exists";
        }

        return buildErrorResponse(
                message,
                HttpStatus.CONFLICT,
                request.getDescription(false));
    }

    private String extractDuplicateKeyMessage(String errorMessage) {
        if (errorMessage == null)
            return null;

        int detailIndex = errorMessage.indexOf("Detail: ");
        if (detailIndex != -1) {
            String detail = errorMessage.substring(detailIndex + 8);

            int bracketIndex = detail.indexOf("]");
            if (bracketIndex != -1) {
                detail = detail.substring(0, bracketIndex).trim();
            }

            if (detail.startsWith("Key ")) {
                detail = detail.substring(4);
            }

            return detail;
        }

        return null;
    }

    // Handle illegal arguments
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex,
            WebRequest request) {
        log.error("Illegal argument: {}", ex.getMessage());
        return buildErrorResponse(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST,
                request.getDescription(false));
    }

    // Handle illegal state
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex, WebRequest request) {
        log.error("Illegal state: {}", ex.getMessage());
        return buildErrorResponse(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST,
                request.getDescription(false));
    }

    // Handle HTTP method not supported
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
            WebRequest request) {
        log.error("HTTP method not supported: {}", ex.getMessage());
        return buildErrorResponse(
                "Request method '" + ex.getMethod() + "' not supported",
                HttpStatus.METHOD_NOT_ALLOWED,
                request.getDescription(false));
    }

    // Handle media type not supported
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
            WebRequest request) {
        log.error("Media type not supported: {}", ex.getMessage());
        return buildErrorResponse(
                "Media type '" + ex.getContentType() + "' not supported. Supported types: "
                        + ex.getSupportedMediaTypes(),
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                request.getDescription(false));
    }

    // Handle missing parameters
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParams(MissingServletRequestParameterException ex,
            WebRequest request) {
        log.error("Missing parameter: {}", ex.getMessage());
        return buildErrorResponse(
                "Required parameter '" + ex.getParameterName() + "' is missing",
                HttpStatus.BAD_REQUEST,
                request.getDescription(false));
    }

    // Handle type mismatch (e.g., passing string for integer parameter)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
            WebRequest request) {
        log.error("Type mismatch: {}", ex.getMessage());
        String message = String.format("Parameter '%s' should be of type %s",
                ex.getName(), ex.getRequiredType().getSimpleName());
        return buildErrorResponse(
                message,
                HttpStatus.BAD_REQUEST,
                request.getDescription(false));
    }

    // Handle no handler found (404)
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFound(NoHandlerFoundException ex, WebRequest request) {
        log.error("No handler found: {}", ex.getMessage());
        return buildErrorResponse(
                "The requested resource was not found",
                HttpStatus.NOT_FOUND,
                request.getDescription(false));
    }

    // Handle transaction exceptions
    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<ErrorResponse> handleTransactionException(TransactionSystemException ex, WebRequest request) {
        log.error("Transaction error: {}", ex.getMessage(), ex);
        return buildErrorResponse(
                "Transaction processing failed",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request.getDescription(false));
    }

    // Handle null pointer exceptions
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse> handleNullPointerException(NullPointerException ex, WebRequest request) {
        log.error("Null pointer exception: {}", ex.getMessage(), ex);
        return buildErrorResponse(
                "An unexpected null value was encountered",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request.getDescription(false));
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwtException(ExpiredJwtException ex, WebRequest request) {
        log.error("JWT token expired: {}", ex.getMessage());
        return buildErrorResponse(
                "JWT token has expired",
                HttpStatus.UNAUTHORIZED,
                request.getDescription(false));
    }

    /**
     * Handle invalid JWT token
     */
    @ExceptionHandler({ MalformedJwtException.class, SignatureException.class, UnsupportedJwtException.class })
    public ResponseEntity<ErrorResponse> handleInvalidJwtException(Exception ex, WebRequest request) {
        log.error("Invalid JWT token: {}", ex.getMessage());
        return buildErrorResponse(
                "Invalid JWT token",
                HttpStatus.UNAUTHORIZED,
                request.getDescription(false));
    }

    /**
     * Handle general authentication exceptions
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        log.error("Authentication failed: {}", ex.getMessage());

        String message = "Authentication failed";
        if (ex instanceof BadCredentialsException) {
            message = "Invalid username or password";
        } else if (ex instanceof DisabledException) {
            message = "Account is disabled";
        } else if (ex instanceof LockedException) {
            message = "Account is locked";
        } else if (ex instanceof AccountExpiredException) {
            message = "Account has expired";
        } else if (ex instanceof CredentialsExpiredException) {
            message = "Credentials have expired";
        } else {
            message = ex.getMessage();
        }

        return buildErrorResponse(
                message,
                HttpStatus.UNAUTHORIZED,
                request.getDescription(false));
    }

    /**
     * Handle access denied exceptions (403 Forbidden)
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        log.error("Access denied: {}", ex.getMessage());

        String message = "You don't have permission to access this resource";

        // Extract role information from the exception if available
        if (ex.getMessage() != null && ex.getMessage().contains("role")) {
            message = "Insufficient privileges. Required role not found.";
        }

        return buildErrorResponse(
                message,
                HttpStatus.FORBIDDEN,
                request.getDescription(false));
    }

}

// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.ExceptionHandler;
// import org.springframework.web.bind.annotation.RestControllerAdvice;

// import lombok.extern.slf4j.Slf4j;

// @RestControllerAdvice
// @Slf4j
// public class GlobalExceptionHandler {

// @ExceptionHandler(Exception.class)
// public ResponseEntity<String> handleException(Exception ex) {
// log.error(ex.getMessage());
// return new ResponseEntity<>("Error: " + ex.getMessage(),
// HttpStatus.INTERNAL_SERVER_ERROR);
// }

// @ExceptionHandler(RuntimeException.class)
// public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
// log.error(ex.getMessage());
// return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
// }

// }
