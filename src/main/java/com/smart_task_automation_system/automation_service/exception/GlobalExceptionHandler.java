package com.smart_task_automation_system.automation_service.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.client.HttpStatusCodeException;

import jakarta.persistence.EntityNotFoundException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /* -------------------- HANDLE CUSTOM EXCEPTION -------------------- */
    @ExceptionHandler(AutomationException.class)
    public ResponseEntity<ErrorResponse> handleAutomationError(AutomationException ex, WebRequest req) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Automation Error",
                ex.getMessage(),
                req
        );
    }


    /* -------------------- HANDLE RestTemplate ERRORS -------------------- */
    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<ErrorResponse> handleRestTemplateError(HttpStatusCodeException ex, WebRequest req) {
        return buildResponse(
                HttpStatus.valueOf(ex.getStatusCode().value()),
                "External Service Error",
                ex.getResponseBodyAsString(),
                req
        );
    }


    /* -------------------- HANDLE DATABASE ERRORS -------------------- */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(EntityNotFoundException ex, WebRequest req) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Database Error",
                ex.getMessage(),
                req
        );
    }


    /* -------------------- HANDLE VALIDATION ERRORS -------------------- */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, WebRequest req) {
        String message = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                message,
                req
        );
    }


    /* -------------------- HANDLE ANY OTHER ERROR -------------------- */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex, WebRequest req) {
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Server Error",
                ex.getMessage(),
                req
        );
    }


    /* -------------------- UTIL: BUILD JSON ERROR RESPONSE -------------------- */
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String error,
            String message,
            WebRequest req
    ) {
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(error)
                .message(message)
                .path(req.getDescription(false).replace("uri=", ""))
                .build();

        return new ResponseEntity<>(response, status);
    }
}
