package com.pranjal.dto;

import com.pranjal.entity.Delivery;


public record DeliveryResponse(
        String id,
        String eventId,
        String endpointId,
        DeliveryStatus status,
        String lastError,
        Integer lastResponseCode
) {

    public static  DeliveryResponse from(Delivery d) {
        return new DeliveryResponse(
                d.getId(), d.getEvent().getId(), d.getEvent().getEndpoint().getId(),
                d.getStatus(), d.getLastError(), d.getLastResponseCode());
    }
}
