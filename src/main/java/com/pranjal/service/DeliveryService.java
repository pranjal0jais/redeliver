package com.pranjal.service;

import com.pranjal.dto.DeliveryResponse;
import com.pranjal.dto.DeliveryStats;
import com.pranjal.dto.DeliveryStatus;
import com.pranjal.entity.Delivery;
import com.pranjal.exception.DeliveryNotReplayableException;
import com.pranjal.exception.ResourceNotFound;
import com.pranjal.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {
    private final DeliveryRepository deliveryRepository;

    public List<DeliveryResponse> getAllDeadDeliveries() {
        log.info("Fetching: All the dead Deliveries");
        return deliveryRepository
                .findAllByStatus(DeliveryStatus.DEAD)
                .stream()
                .map(DeliveryResponse::from)
                .toList();
    }

    @Transactional
    public void replayDelivery(String id) {
        Delivery d = deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Delivery not found with delivery_id: " + id));

        if (!d.getStatus().equals(DeliveryStatus.DEAD)) {
            log.error("Delivery with id: {}, is not DEAD and cannot be replayed", id);
            throw new DeliveryNotReplayableException("Delivery " + id + " is " + d.getStatus() +
                    "; only DEAD deliveries can be replayed");
        }

        d.setStatus(DeliveryStatus.PENDING);
        d.setAttemptCount(0);
        d.setLastError(null);
        d.setLastResponseCode(null);
        d.setNextAttemptAt(Instant.now());
    }

    public DeliveryStats getDeliveryStats() {
        return new DeliveryStats(
                deliveryRepository.countAllByStatus(DeliveryStatus.PENDING),
                deliveryRepository.countAllByStatus(DeliveryStatus.SUCCEEDED),
                deliveryRepository.countAllByStatus(DeliveryStatus.DEAD)
        );
    }
}
