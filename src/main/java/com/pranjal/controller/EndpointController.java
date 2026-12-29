package com.pranjal.controller;

import com.pranjal.dto.CreateEndpointRequest;
import com.pranjal.dto.EndpointResponse;
import com.pranjal.service.EndpointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
public class EndpointController {

    private final EndpointService endpointService;

    @PostMapping
    public ResponseEntity<EndpointResponse> create(@Valid @RequestBody CreateEndpointRequest request) {
        return new ResponseEntity<>(endpointService.createEndpoint(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EndpointResponse>> getAllEndpoint() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(endpointService.getAllActiveEndpoint());
    }

    @GetMapping("/{endpointId}")
    public ResponseEntity<EndpointResponse> getEndpointById(@PathVariable("endpointId") String endpointId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(endpointService.getEndpointById(endpointId));
    }

    @DeleteMapping("/{endpointId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEndpoint(@PathVariable("endpointId") String endpointId) {
        endpointService.deactivate(endpointId);
    }
}