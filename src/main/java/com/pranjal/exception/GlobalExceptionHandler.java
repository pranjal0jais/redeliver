package com.pranjal.exception;

import com.pranjal.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidUrlException.class)
    public ResponseEntity<ErrorResponse> invalidUrlException(InvalidUrlException e) {
        log.error("Failure: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                                e.getMessage(),
                                "BAD_REQUEST",
                                HttpStatus.BAD_REQUEST.value()
                        )
                );
    }

    @ExceptionHandler(ResourceNotFound.class)
    public ResponseEntity<ErrorResponse> endpointNotFoundException(ResourceNotFound e) {
        log.error("Failure: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                                e.getMessage(),
                                "NOT_FOUND",
                                HttpStatus.NOT_FOUND.value()
                        )
                );
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ErrorResponse> restClientResponseException(RestClientResponseException e) {
        log.error("Failure: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.valueOf(e.getStatusCode().value()))
                .body(new ErrorResponse(
                                e.getMessage(),
                                e.getStatusText(),
                                e.getStatusCode().value()
                        )
                );
    }

    @ExceptionHandler(DeliveryNotReplayableException.class)
    public ResponseEntity<ErrorResponse> deliveryNotReplayableExceptionDeliveryNotReplayableException(DeliveryNotReplayableException e) {
        log.error("Failure: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                                "Only Dead deliveries can be replayed",
                                "CONFLICT",
                                HttpStatus.CONFLICT.value()
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unexpectedException(Exception e) {
        log.error("Failure: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                                e.toString(),
                                "INTERNAL_SERVER_ERROR",
                                HttpStatus.INTERNAL_SERVER_ERROR.value()
                        )
                );
    }
}
