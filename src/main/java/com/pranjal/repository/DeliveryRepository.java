package com.pranjal.repository;

import com.pranjal.dto.DeliveryStatus;
import com.pranjal.entity.Delivery;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, String> {

    @EntityGraph(attributePaths = {"event", "event.endpoint"})
    List<Delivery> findAllByStatus(DeliveryStatus status);

    @EntityGraph(attributePaths = {"event", "event.endpoint"})
    List<Delivery> findTop100ByStatusAndNextAttemptAtBeforeAndEventEndpointIsActiveTrueOrderByNextAttemptAt
            (DeliveryStatus status, Instant now);

    long countAllByStatus(DeliveryStatus status);
}
