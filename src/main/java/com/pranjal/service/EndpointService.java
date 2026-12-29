package com.pranjal.service;

import com.pranjal.exception.InvalidUrlException;
import com.pranjal.dto.CreateEndpointRequest;
import com.pranjal.dto.EndpointResponse;
import com.pranjal.entity.Endpoint;
import com.pranjal.exception.ResourceNotFound;
import com.pranjal.repository.EndpointRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class EndpointService {
    private final EndpointRepository endpointRepository;

    public EndpointResponse createEndpoint(CreateEndpointRequest request) {
        log.info("Received endpoint request: endpoint: {}", request.name());

        if (!request.targetUrl().startsWith("https://") && !request.targetUrl().startsWith("http://")) {
            log.error("targetUrl must use http or https for {}", request.name());
            throw new InvalidUrlException(
                    "targetUrl must use http or https");
        }

        Endpoint saved = endpointRepository.save(Endpoint.builder()
                .name(request.name())
                .targetUrl(request.targetUrl())
                .isActive(true)
                .build());

        log.info("Endpoint saved: endpoint_id: {}", saved.getId());

        return new EndpointResponse(
                saved.getId(),
                saved.getName(),
                saved.getTargetUrl(),
                saved.isActive(),
                "/in/" + saved.getId());
    }

    public EndpointResponse getEndpointById(String id) {
        log.info("Fetching: endpoint with id: {}", id);
        Endpoint e = endpointRepository.findByIdAndIsActiveIsTrue(id)
                .orElseThrow(() -> new ResourceNotFound("Endpoint not found for endpoint_id: " + id));

        return EndpointResponse.from(e);
    }

    public List<EndpointResponse> getAllActiveEndpoint() {
        log.info("Fetching: All active endpoints");
        return endpointRepository.findAllByIsActiveIsTrue().stream().map(EndpointResponse::from).toList();
    }

    @Transactional
    public void deactivate(String id) {
        Endpoint e = endpointRepository.findByIdAndIsActiveIsTrue(id)
                .orElseThrow(() -> new ResourceNotFound("Endpoint not found for endpoint_id: " + id));

        e.setActive(false);
        log.info("Endpoint with id: {} deactivated", id);
    }


}
