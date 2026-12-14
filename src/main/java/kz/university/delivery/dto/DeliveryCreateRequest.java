package kz.university.delivery.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record DeliveryCreateRequest(
        @NotBlank(message = "Бастапқы мекенжай міндетті.")
        @Size(max = 255, message = "Бастапқы мекенжай 255 таңбадан аспауы керек.")
        String originAddress,

        @NotBlank(message = "Жеткізу мекенжайы міндетті.")
        @Size(max = 255, message = "Жеткізу мекенжайы 255 таңбадан аспауы керек.")
        String destinationAddress,

        @Email(message = "Клиенттің электрондық поштасы дұрыс форматта болуы керек.")
        String customerEmail,

        @FutureOrPresent(message = "Жеткізу күні бүгінгі күннен ерте болмауы керек.")
        LocalDate estimatedDeliveryDate
) {
}
