package com.pranjal.service;

import com.pranjal.entity.Delivery;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Set;

@Service
public class SenderService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private static final Set<String> SKIP_HEADERS = Set.of(
            "host", "content-length", "content-type", "connection", "keep-alive",
            "transfer-encoding", "expect", "upgrade", "te", "trailer",
            "accept-encoding", "authorization", "proxy-authorization", "cookie");

    public SenderService(RestClient.Builder builder, ObjectMapper objectMapper) {
        this.restClient = builder.build();
        this.objectMapper = objectMapper;
    }

    public ResponseEntity<Void> send(Delivery d) {
        String type = d.getEvent().getContentType();
        byte[] body = d.getEvent().getBody();
        String json = d.getEvent().getHeader();
        Map<String, String> originalHeader = (json == null || json.isBlank())
                ? Map.of()
                : objectMapper.readValue(json, new TypeReference<Map<String, String>>() {
        });

        return restClient.post()
                .uri(d.getEvent().getEndpoint().getTargetUrl())
                .header("Content-Type", type != null ? type : "application/json")
                .header("X-Delivery-Id", d.getId())
                .headers(headers -> {
                            originalHeader.forEach((name, value) -> {
                                if (!SKIP_HEADERS.contains(name.toLowerCase())) {
                                    headers.set(name, value);
                                }
                            });
                        }
                )
                .body(body != null ? body : new byte[0])
                .retrieve()
                .toBodilessEntity();
    }
}