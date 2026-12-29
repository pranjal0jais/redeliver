package com.pranjal.dto;

import com.pranjal.entity.Endpoint;

public record EndpointResponse(
        String id,
        String name,
        String targetUrl,
        boolean active,
        String ingestPath) {
    public static EndpointResponse from(Endpoint e) {
        return new EndpointResponse(e.getId(), e.getName(), e.getTargetUrl(), e.isActive(), "/in/" + e.getId());
    }
}
