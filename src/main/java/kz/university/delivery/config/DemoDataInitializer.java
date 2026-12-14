package kz.university.delivery.config;

import kz.university.delivery.entity.Courier;
import kz.university.delivery.entity.Customer;
import kz.university.delivery.entity.Delivery;
import kz.university.delivery.entity.DeliveryStatus;
import kz.university.delivery.repository.CourierRepository;
import kz.university.delivery.repository.CustomerRepository;
import kz.university.delivery.repository.DeliveryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DemoDataInitializer {

    @Bean
    CommandLineRunner loadDemoData(CustomerRepository customerRepository,
                                   CourierRepository courierRepository,
                                   DeliveryRepository deliveryRepository) {
        return args -> {
            Customer customer = customerRepository.findByEmailIgnoreCase("customer@example.com")
                    .orElseGet(() -> customerRepository.save(
                            new Customer("Демо клиент", "customer@example.com", "+7 700 000 00 01")));
            if (!"Демо клиент".equals(customer.getFullName())) {
                customer.setFullName("Демо клиент");
                customerRepository.save(customer);
            }

            Courier courier = courierRepository.findAll().stream().findFirst()
                    .orElseGet(() -> courierRepository.save(new Courier("Демо курьер", "+7 700 000 00 02")));
            if (!"Демо курьер".equals(courier.getFullName())) {
                courier.setFullName("Демо курьер");
                courierRepository.save(courier);
            }

            Delivery delivery = deliveryRepository.findByTrackingNumberIgnoreCase("DEMO-0001")
                    .orElseGet(Delivery::new);
            if (delivery.getId() == null) {
                delivery.setTrackingNumber("DEMO-0001");
            }
            delivery.setOriginAddress("Алматы қаласындағы қойма");
            delivery.setDestinationAddress("Алматы қаласы, Абай даңғылы, 10");
            delivery.setEstimatedDeliveryDate(LocalDate.now().plusDays(2));
            delivery.setStatus(DeliveryStatus.CREATED);
            delivery.setCustomer(customer);
            deliveryRepository.save(delivery);
        };
    }
}
