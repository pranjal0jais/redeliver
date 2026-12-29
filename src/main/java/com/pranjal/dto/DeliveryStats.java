package com.pranjal.dto;


public record DeliveryStats(
        long pendingCount,
        long succeededCount,
        long deadCount
) {
}
