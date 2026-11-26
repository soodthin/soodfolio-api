package com.soodfolio.api.exception;

import com.soodfolio.api.dto.ErrorResponseDto;
import com.soodfolio.api.service.I18nService;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;



import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final I18nService i18nService;

    // 1. LSP & OCP: Catch any BaseApiException subclass generically with localization support
    @ExceptionHandler(BaseApiException.class)
    public ResponseEntity<ErrorResponseDto> handleBaseApiException(
            BaseApiException ex, HttpServletRequest request) {
        log.warn("Application business exception [{}]: {}", ex.getStatus(), ex.getMessage());
        String localizedMessage = i18nService.getMessage(ex.getMessage());
        return buildErrorResponse(ex.getStatus(), localizedMessage, request);
    }

    // 2. 400 Bad Request - Validation Failures (@Valid) with localized error messages
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.put(fieldName, errorMessage);
        });

        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(i18nService.getMessage("common.validation_failed"))
                .path(request.getRequestURI())
                .validationErrors(validationErrors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    // 3. 401 Unauthorized - BadCredentialsException from Spring Security
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDto> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, i18nService.getMessage("auth.invalid_credentials"), request);
    }

    // 4. 403 Forbidden - AccessDeniedException
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Access denied: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.FORBIDDEN, i18nService.getMessage("auth.access_denied"), request);
    }

    // 5. 400 Bad Request - File Upload size exceeded
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponseDto> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {
        log.warn("Uploaded file exceeds maximum allowed size: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, i18nService.getMessage("upload.server_size_exceeded"), request);
    }

    // 6. 409 Conflict - Optimistic Locking Concurrency Failures
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockException.class})
    public ResponseEntity<ErrorResponseDto> handleOptimisticLockingFailure(
            Exception ex, HttpServletRequest request) {
        log.warn("Optimistic locking or concurrency conflict: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.CONFLICT, i18nService.getMessage("common.concurrency_conflict"), request);
    }

    // 6b. 409 Conflict - Database Data Integrity Constraint Violations
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation: {}", ex.getClass().getSimpleName());
        return buildErrorResponse(HttpStatus.CONFLICT, i18nService.getMessage("common.data_integrity_violation"), request);
    }

    // 6c. 400 Bad Request - Malformed JSON Body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("Malformed JSON request body: {}", ex.getClass().getSimpleName());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, i18nService.getMessage("common.malformed_json"), request);
    }

    // 6d. 400 Bad Request - Invalid Path/Query Parameter Type (e.g., invalid UUID)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Invalid request parameter '{}': {}", ex.getName(), ex.getClass().getSimpleName());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, i18nService.getMessage("common.invalid_parameter"), request);
    }

    // 7. 404 Not Found - Spring Boot 3.4 Resource Not Found
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNoResourceFound(
            NoResourceFoundException ex, HttpServletRequest request) {
        log.warn("Resource path not found [404]: {}", ex.getResourcePath());
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // 8. 500 Internal Server Error - Catch-all for unhandled unexpected exceptions
    @ExceptionHandler(Exception.class)

    public ResponseEntity<ErrorResponseDto> handleGlobalException(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled server error: ", ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, i18nService.getMessage("common.server_error"), request);
    }

    private ResponseEntity<ErrorResponseDto> buildErrorResponse(
            HttpStatus status, String message, HttpServletRequest request) {
        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(status).body(errorDto);
    }
}
