package com.exam.accountservice.exception;

import com.exam.accountservice.dto.TransactionResponse;
import com.exam.accountservice.entity.AccountType;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Translates exceptions into the API's standard {@link TransactionResponse} error body.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    static final String INVALID_ACCOUNT_TYPE = "Account type is invalid. Allowed values: S (Savings), C (Checking)";
    static final String MALFORMED_REQUEST = "Malformed JSON request";
    static final String DUPLICATE_EMAIL = "Email already exists";

    /** Bean-validation failures: reports every failing field, in the order fields appear in the request. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<TransactionResponse> handleValidation(MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();
        List<String> fieldOrder = declaredFieldNames(result.getTarget());

        String description = result.getFieldErrors().stream()
                .sorted(Comparator.comparingInt((FieldError e) -> indexOf(fieldOrder, e.getField()))
                        .thenComparing(FieldError::getDefaultMessage))
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining(", "));

        return build(HttpStatus.BAD_REQUEST, description);
    }

    /** Unparseable JSON, or a value that cannot be converted (e.g. an unknown accountType). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<TransactionResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof InvalidFormatException
                && AccountType.class.equals(((InvalidFormatException) cause).getTargetType())) {
            return build(HttpStatus.BAD_REQUEST, INVALID_ACCOUNT_TYPE);
        }
        return build(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<TransactionResponse> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content-Type must be application/json");
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<TransactionResponse> handleDuplicate(DuplicateEmailException ex) {
        return build(HttpStatus.CONFLICT, DUPLICATE_EMAIL);
    }

    /** Safety net for a concurrent insert that slips past the existence check and hits the unique index. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<TransactionResponse> handleIntegrity(DataIntegrityViolationException ex) {
        LOG.warn("Data integrity violation", ex);
        return build(HttpStatus.CONFLICT, DUPLICATE_EMAIL);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<TransactionResponse> handleUnexpected(Exception ex) {
        LOG.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    private static ResponseEntity<TransactionResponse> build(HttpStatus status, String description) {
        return ResponseEntity.status(status).body(TransactionResponse.failure(status.value(), description));
    }

    private static List<String> declaredFieldNames(Object target) {
        if (target == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(target.getClass().getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.toList());
    }

    private static int indexOf(List<String> fieldOrder, String field) {
        int index = fieldOrder.indexOf(field);
        return index < 0 ? Integer.MAX_VALUE : index;
    }
}
