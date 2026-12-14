package kz.university.delivery.dto;

import kz.university.delivery.entity.DeliveryStatus;
import jakarta.validation.constraints.NotNull;

public record DeliveryStatusRequest(
        @NotNull(message = "Жеткізу күйі міндетті.")
        DeliveryStatus status
) {
}
