package com.pranjal.controller;

import com.pranjal.dto.DeliveryResponse;
import com.pranjal.dto.DeliveryStats;
import com.pranjal.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @GetMapping
    public ResponseEntity<List<DeliveryResponse>> getDeadDeliveries() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(deliveryService.getAllDeadDeliveries());
    }

    @PatchMapping("/replay/{deliveryId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void replayDelivery(@PathVariable("deliveryId") String deliveryId) {
        deliveryService.replayDelivery(deliveryId);
    }

    @GetMapping("/stats")
    public ResponseEntity<DeliveryStats> getDeliveryStats() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(deliveryService.getDeliveryStats());
    }
}
