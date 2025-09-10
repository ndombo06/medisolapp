package com.invenico.maas.commons.exceptions;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class ApiErrorHandler extends ResponseEntityExceptionHandler {

    private static final String MESSAGE = "### An error occurred: {}";

    public static Throwable getRootException(Throwable exception) {
        Throwable rootException = exception;
        while (rootException.getCause() != null) {
            rootException = rootException.getCause();
        }
        return rootException;
    }

    @ExceptionHandler({RecordNotFoundException.class})
    public ResponseEntity<ApiResponse> handleNotFound(RecordNotFoundException ex) {

        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.NOT_FOUND.value(), ex.getLocalizedMessage());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({InvalidRequestException.class})
    public ResponseEntity<ApiResponse> handleNotFound(InvalidRequestException ex) {

        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.BAD_REQUEST.value(), ex.getLocalizedMessage());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({InvalidArgumentException.class})
    public ResponseEntity<ApiResponse> handleNotFound(InvalidArgumentException ex) {

        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.BAD_REQUEST.value(), ex.getLocalizedMessage());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({RecordExistsException.class})
    public ResponseEntity<ApiResponse> handleRecordExistsException(RecordExistsException ex) {

        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.CONFLICT.value(), ex.getLocalizedMessage());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({IllegalStateException.class})
    public ResponseEntity<ApiResponse> handleRecordMissingRecordsException(IllegalStateException ex) {

        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getLocalizedMessage());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({ConstraintViolationException.class})
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex) {

        log.error(MESSAGE, ex.getLocalizedMessage());
        StringBuilder errors = new StringBuilder();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            errors.append(violation.getMessage())
                    .append(", ");
        }
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.BAD_REQUEST.value(), errors.toString());
        return new ResponseEntity<>(
                apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Object> handleDataIntegrityViolationException(Exception ex) {
        String message = getRootException(ex).getLocalizedMessage();
        if (message.contains("Column")) {
            message = message.replace("Column", "Field");
        }
        if (message.contains("Duplicate")) {
            message = message.replace(message.substring(message.indexOf("for")), ". This value must be unique.");
        }
        if (message.contains("Cannot delete or update a parent row")) {
            message = "This record cannot be deleted or updated because it may be used by another record.";
        }
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.BAD_REQUEST.value(), message);
        return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DisabledException.class)
    public final ResponseEntity<ApiResponse> handleBadCredentialsException(DisabledException ex) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getMessage());
        return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public final ResponseEntity<ApiResponse> handleBadCredentialsException(BadCredentialsException ex) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getMessage());
        return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(LockedException.class)
    public final ResponseEntity<ApiResponse> handleBadCredentialsException(LockedException ex) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getMessage());
        return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
    }

    // 401
    @ExceptionHandler({AccessDeniedException.class})
    public ResponseEntity<Object> handleAccessDenied(final AccessDeniedException exception) {
        log.error("403 Status Code {}", exception.getMessage());
        String error =
                exception.getMessage();
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.FORBIDDEN.value(), error);
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({org.springframework.security.access.AccessDeniedException.class})
    public ResponseEntity<Object> handleAccessDenied(final org.springframework.security.access.AccessDeniedException exception) {
        log.error("401 Status Code : {}", exception.getMessage());
        String error =
                exception.getMessage();
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.FORBIDDEN.value(), error);
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(FileNotFoundException.class)
    public final ResponseEntity<ApiResponse> handleRecordNotFoundException(FileNotFoundException ex) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.NOT_FOUND.value(), ex.getMessage());
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(FileStorageException.class)
    public final ResponseEntity<ApiResponse> handleIllegalOperationException(FileStorageException ex) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.NOT_ACCEPTABLE.value(), ex.getMessage());
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_ACCEPTABLE);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        log.error("---> Message not readable : {}", ex.getMessage(), ex);
        return super.handleHttpMessageNotReadable(ex, headers, status, request);
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ApiResponse> handleAllExceptions(Throwable t) {
        log.error("---> Exception : {}", t.getMessage(), t);
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.CONFLICT.value(), "Failed to process the request");
        return new ResponseEntity<>(apiResponse, HttpStatus.CONFLICT);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        log.error(MESSAGE, ex.getLocalizedMessage());
        StringBuilder errors = new StringBuilder();
        ex.getBindingResult().getFieldErrors()
                .forEach(error ->  errors.append(error.getDefaultMessage())
                        .append(","));

        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.BAD_REQUEST.value(), errors.toString());
        return new ResponseEntity<>(
                apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }
}
