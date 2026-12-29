package com.pranjal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Endpoint endpoint;

    private String method;
    @Column(columnDefinition = "TEXT")
    private String header;
    private String contentType;
    @Column(columnDefinition = "MEDIUMBLOB")
    private byte[] body;

    @CreationTimestamp
    private Instant receivedAt;
}
