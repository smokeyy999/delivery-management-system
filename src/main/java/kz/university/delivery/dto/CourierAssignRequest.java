package kz.university.delivery.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CourierAssignRequest(
        @NotNull(message = "Курьер идентификаторы міндетті.")
        @Positive(message = "Курьер идентификаторы нөлден үлкен болуы керек.")
        Long courierId
) {
}
