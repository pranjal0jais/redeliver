package com.pranjal.dto;

public record ErrorResponse(
        String message,
        String status,
        int statusCode
) {
}
