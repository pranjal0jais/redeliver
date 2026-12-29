
package com.pranjal.scheduler;

import com.pranjal.dto.DeliveryStatus;
import com.pranjal.entity.Delivery;
import com.pranjal.repository.DeliveryRepository;
import com.pranjal.service.SenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.concurrent.Executors;

@Component
@Slf4j
@RequiredArgsConstructor
public class Dispatcher {

    @Value("${redeliver.max-retries}")
    private int MAX_ATTEMPTS;

    private final DeliveryRepository deliveryRepository;
    private final SenderService senderService;

    @Scheduled(fixedDelayString = "${redeliver.poll-interval-ms:5000}")
    public void dispatch() {
        var deliveries = deliveryRepository
                .findTop100ByStatusAndNextAttemptAtBeforeAndEventEndpointIsActiveTrueOrderByNextAttemptAt(
                        DeliveryStatus.PENDING, Instant.now());
        try (var pool = Executors.newFixedThreadPool(10)) {
            for (var delivery : deliveries) {
                pool.submit(() -> {
                    try {
                        deliver(delivery);
                    } catch (Exception e) {
                        log.error("Could not process delivery={}", delivery.getId(), e);
                    }
                });
            }
        }
    }

    private void deliver(Delivery delivery) {
        try {
            var response = senderService.send(delivery);

            delivery.setStatus(DeliveryStatus.SUCCEEDED);
            delivery.setLastResponseCode(response.getStatusCode().value());
            delivery.setLastError(null);
            log.info("Send Successful: delivery={}", delivery.getId());

        } catch (Exception ex) {
            handleFailure(delivery, ex);
        }

        deliveryRepository.save(delivery);
    }

    private void handleFailure(Delivery delivery, Exception ex) {
        log.warn("Send failed: delivery={}", delivery.getId());
        delivery.setAttemptCount(delivery.getAttemptCount() + 1);
        delivery.setLastError(ex.getClass().getSimpleName());

        if (ex instanceof RestClientResponseException responseException) {
            delivery.setLastResponseCode(
                    responseException.getStatusCode().value());
        }

        if (delivery.getAttemptCount() >= MAX_ATTEMPTS) {
            delivery.setStatus(DeliveryStatus.DEAD);
            log.error("Delivery failed permanently: {}", delivery.getId());
            return;
        }

        scheduleNextAttempt(delivery);
    }

    private void scheduleNextAttempt(Delivery delivery) {
        long delay = 30L * (1L << (delivery.getAttemptCount() - 1));

        delivery.setNextAttemptAt(Instant.now().plusSeconds(delay));

        log.warn("Retry scheduled: delivery={} attempt={} nextAttempt={}",
                delivery.getId(),
                delivery.getAttemptCount(),
                delivery.getNextAttemptAt());
    }
}
