package com.invenico.maas.commons.exceptions;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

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
        ex.printStackTrace();
        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.NOT_FOUND.value(), ex.getLocalizedMessage(),
                        new RecordNotFoundException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({InvalidRequestException.class})
    public ResponseEntity<ApiResponse> handleNotFound(InvalidRequestException ex) {
        ex.printStackTrace();
        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.BAD_REQUEST.value(), ex.getLocalizedMessage(),
                        new InvalidRequestException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({InvalidArgumentException.class})
    public ResponseEntity<ApiResponse> handleNotFound(InvalidArgumentException ex) {
        ex.printStackTrace();
        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.BAD_REQUEST.value(), ex.getLocalizedMessage(),
                        new InvalidArgumentException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({RecordExistsException.class})
    public ResponseEntity<ApiResponse> handleRecordExistsException(RecordExistsException ex) {
        ex.printStackTrace();
        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.CONFLICT.value(), ex.getLocalizedMessage(),
                        new RecordExistsException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({IllegalStateException.class})
    public ResponseEntity<ApiResponse> handleRecordMissingRecordsException(IllegalStateException ex) {
        ex.printStackTrace();
        log.error(MESSAGE, ex.getLocalizedMessage());
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getLocalizedMessage(),
                        new IllegalStateException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({ConstraintViolationException.class})
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        ex.printStackTrace();
        log.error(MESSAGE, ex.getLocalizedMessage());
        List<String> errors = new ArrayList<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            errors.add(violation.getRootBeanClass().getName() + " " +
                    violation.getPropertyPath() + ": " + violation.getMessage());
        }
        ApiResponse apiResponse =
                ApiResponse.with(HttpStatus.BAD_REQUEST.value(), ex.getLocalizedMessage(), errors.toString());
        return new ResponseEntity<>(
                apiResponse, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Object> handleDataIntegrityViolationException(WebRequest request, Exception ex) {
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
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.BAD_REQUEST.value(), message,
                new RecordNotFoundException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DisabledException.class)
    public final ResponseEntity<ApiResponse> handleBadCredentialsException(DisabledException ex, WebRequest request) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(),
                new DisabledException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public final ResponseEntity<ApiResponse> handleBadCredentialsException(BadCredentialsException ex, WebRequest request) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(),
                new BadCredentialsException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(LockedException.class)
    public final ResponseEntity<ApiResponse> handleBadCredentialsException(LockedException ex, WebRequest request) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(),
                new LockedException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
    }

    // 401
    @ExceptionHandler({AccessDeniedException.class})
    public ResponseEntity<Object> handleAccessDenied(final AccessDeniedException exception, final WebRequest request) {
        exception.printStackTrace();
        logger.error("403 Status Code", exception);
        String error =
                exception.getMessage();
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.FORBIDDEN.value(), error,
                new AccessDeniedException(exception.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({org.springframework.security.access.AccessDeniedException.class})
    public ResponseEntity<Object> handleAccessDenied(final org.springframework.security.access.AccessDeniedException exception, final WebRequest request) {
        exception.printStackTrace();
        logger.error("401 Status Code", exception);
        String error =
                exception.getMessage();
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.FORBIDDEN.value(), error,
                new AccessDeniedException(exception.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, new HttpHeaders(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(FileNotFoundException.class)
    public final ResponseEntity<ApiResponse> handleRecordNotFoundException(FileNotFoundException ex, WebRequest request) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.NOT_FOUND.value(), ex.getMessage(),
                new FileNotFoundException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(FileStorageException.class)
    public final ResponseEntity<ApiResponse> handleIllegalOperationException(FileStorageException ex, WebRequest request) {
        ApiResponse apiResponse = ApiResponse.with(HttpStatus.NOT_ACCEPTABLE.value(), ex.getMessage(),
                new FileStorageException(ex.getMessage()).toString());
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_ACCEPTABLE);
    }

//
//    @ExceptionHandler(Throwable.class)
//    public ResponseEntity<ApiResponse> handleAllExceptions(Throwable t) {
//        ApiResponse apiResponse = ApiResponse.with(HttpStatus.INTERNAL_SERVER_ERROR.value(), t.getMessage(),
//                t.getLocalizedMessage());
//        return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
}
