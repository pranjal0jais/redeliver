package com.pranjal.entity;


import com.pranjal.dto.DeliveryStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "deliveries", indexes = @Index(columnList = "status, nextAttemptAt"))
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Event event;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;
    private int attemptCount;
    private Instant nextAttemptAt;
    private Integer lastResponseCode;
    private String lastError;
}
