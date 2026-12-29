package com.pranjal.controller;

import com.pranjal.dto.IngestionResponse;
import com.pranjal.service.IngestionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/in")
@RequiredArgsConstructor
public class IngestionController {

    private final IngestionService ingestionService;

    @Value("${redeliver.max-size}")
    private long MAX_BYTES;

    @PostMapping("/{endpointId}")
    public ResponseEntity<IngestionResponse> ingest(@PathVariable(name = "endpointId") String endpointId,
                                                    @RequestBody(required = false) byte[] body,
                                                    @RequestHeader HttpHeaders header,
                                                    HttpServletRequest httpServletRequest
    ) {
        if (body != null && body.length > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE);
        }

        String method = httpServletRequest.getMethod();

        return new ResponseEntity<>(
                ingestionService.ingest(endpointId, body, method, header),
                HttpStatus.ACCEPTED
        );
    }

}
