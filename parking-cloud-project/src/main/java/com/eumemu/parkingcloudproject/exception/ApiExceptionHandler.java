package com.eumemu.parkingcloudproject.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Devolve a mensagem apenas para os erros de negócio conhecidos. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ParkingNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(ParkingNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(ParkingAlreadyCheckedOutException.class)
    public ResponseEntity<Map<String, Object>> alreadyCheckedOut(ParkingAlreadyCheckedOutException e) {
        return error(HttpStatus.CONFLICT, e);
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, RuntimeException e) {
        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", e.getMessage()));
    }
}
