package kz.university.delivery.dto;

import kz.university.delivery.entity.DeliveryStatus;

import java.time.Instant;
import java.time.LocalDate;

public record DeliveryResponse(
        Long id,
        String trackingNumber,
        String originAddress,
        String destinationAddress,
        DeliveryStatus status,
        Instant createdAt,
        LocalDate estimatedDeliveryDate,
        String customerName,
        String customerEmail,
        String courierName
) {
}
