package com.pranjal.service;

import com.pranjal.dto.DeliveryStatus;
import com.pranjal.dto.IngestionResponse;
import com.pranjal.entity.Delivery;
import com.pranjal.entity.Endpoint;
import com.pranjal.entity.Event;
import com.pranjal.exception.ResourceNotFound;
import com.pranjal.repository.DeliveryRepository;
import com.pranjal.repository.EndpointRepository;
import com.pranjal.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class IngestionService {

    private final EndpointRepository endpointRepository;
    private final EventRepository eventRepository;
    private final DeliveryRepository deliveryRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public IngestionResponse ingest(String endpointId, byte[] payload, String method, HttpHeaders header) {
        Endpoint endpoint = endpointRepository.findById(endpointId)
                .filter(Endpoint::isActive)
                .orElseThrow(() -> new ResourceNotFound("Endpoint not found for endpoint_id: " + endpointId));

        byte[] body = (payload == null) ? new byte[0] : payload;

        Event event = eventRepository.save(
                Event.builder()
                        .body(body)
                        .endpoint(endpoint)
                        .header(objectMapper.writeValueAsString(header.toSingleValueMap()))
                        .contentType(header.getFirst(HttpHeaders.CONTENT_TYPE))
                        .method(method)
                        .build()
        );

        deliveryRepository.save(Delivery.builder()
                .event(event)
                .status(DeliveryStatus.PENDING)
                .attemptCount(0)
                .nextAttemptAt(Instant.now())
                .build());

        log.info("Received: event={} endpoint={}", event.getId(), endpointId);

        return new IngestionResponse(event.getId());

    }
}
