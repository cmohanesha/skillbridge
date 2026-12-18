package com.skillbridge.tracker.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    record ErrorResponse(Instant timestamp, int status, String error, String message, String path,
                         List<FieldError> fieldErrors) {
        record FieldError(String field, Object rejectedValue, String message) {}
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorResponse> handleApi(ApiException ex, HttpServletRequest req) {
        return error(ex.getStatus(), ex.getMessage(), req, List.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<ErrorResponse.FieldError> fields=ex.getBindingResult().getFieldErrors().stream()
            .map(e->new ErrorResponse.FieldError(e.getField(),e.getRejectedValue(),e.getDefaultMessage())).toList();
        return error(HttpStatus.BAD_REQUEST,"Validation failed",req,fields);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return error(HttpStatus.BAD_REQUEST,"Malformed JSON request",req,List.of());
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest req) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error",req,List.of());
    }
    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest req,
                                                 List<ErrorResponse.FieldError> fields) {
        ErrorResponse body=new ErrorResponse(Instant.now(),status.value(),status.getReasonPhrase(),message,
            req.getRequestURI(),fields);
        return ResponseEntity.status(status).body(body);
    }
}
