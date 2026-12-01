package com.ambika.invoiceSaas.exception;

import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        LOGGER.warn("Validation failed: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseUtil.badRequest("Validation failed: " + errors.values().stream().findFirst().orElse("Invalid input")));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> handleResourceNotFound(ResourceNotFoundException exception) {
        LOGGER.warn("Resource not found : {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ResponseUtil.notFound(exception.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse> handleBusinessException(BusinessException exception) {
        LOGGER.warn("Business exception : {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseUtil.badRequest(exception.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse> handleValidationException(ValidationException exception) {
        LOGGER.warn("Validation exception : {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseUtil.badRequest(exception.getMessage()));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse> handleUnauthorizedException(UnauthorizedException exception) {
        LOGGER.warn("Unauthorized access : {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ResponseUtil.unauthorized(exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse> handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        LOGGER.error("Database constraint violation: {}", exception.getMessage(), exception);
        String msg = "Action could not be completed because this record is linked to other transactions or already exists.";
        String exMsg = exception.getMessage() != null ? exception.getMessage().toLowerCase() : "";
        if (exMsg.contains("duplicate") || exMsg.contains("unique")) {
            msg = "A record with this number or unique identifier already exists. Please try again with a unique number.";
        } else if (exMsg.contains("foreign key") || exMsg.contains("constraint")) {
            msg = "This record cannot be deleted because it is linked to other active records.";
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ResponseUtil.conflict(msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleException(Exception exception) {
        LOGGER.error("Unexpected exception: {}", exception.getMessage(), exception);
        String msg = "Something went wrong while processing your request. Please try again or contact support.";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseUtil.serverError(msg));
    }
}
