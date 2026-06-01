package com.autoloan.exception;
import com.autoloan.model.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.UUID;
@Slf4j
@ControllerAdvice
public class RestExceptionHandler {
    // --------------------------------------------
    // Captura errores de negocio (validaciones)
    // --------------------------------------------
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
        log.error("BusinessException: {}", ex.getMessage());
        ErrorResponse resp = new ErrorResponse();
        resp.setType("about:blank");
        resp.setTitle("Error de validación");
        resp.setStatus(400);
        resp.setDetail(ex.getMessage());
        resp.setInstance("");
        resp.setTraceId(UUID.randomUUID().toString());
        resp.setTimestamp(DateTimeFormatter.ISO_INSTANT.format(Instant.now()));
        ErrorResponse.ErrorDetail detail = new ErrorResponse.ErrorDetail();
        detail.setValue("1");                 // catálogo (1 = Bad Request)
        detail.setDescription("Bad Request");
        resp.setErrors(Collections.singletonList(detail));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
    }
    // --------------------------------------------
    // Errores inesperados del sistema
    // --------------------------------------------
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
        log.error("Unexpected error", ex);
        ErrorResponse resp = new ErrorResponse();
        resp.setType("about:blank");
        resp.setTitle("Error interno del servidor");
        resp.setStatus(500);
        resp.setDetail("Server Error");
        resp.setInstance("");
        resp.setTraceId(UUID.randomUUID().toString());
        resp.setTimestamp(DateTimeFormatter.ISO_INSTANT.format(Instant.now()));
        ErrorResponse.ErrorDetail detail = new ErrorResponse.ErrorDetail();
        detail.setValue("1");                 // catálogo para server error
        detail.setDescription("Server Error");
        resp.setErrors(Collections.singletonList(detail));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
    }
}