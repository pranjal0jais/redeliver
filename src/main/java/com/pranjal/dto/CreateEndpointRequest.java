package com.pranjal.dto;


import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record CreateEndpointRequest(
        @NotBlank String name,
        @NotBlank @URL String targetUrl
){}
