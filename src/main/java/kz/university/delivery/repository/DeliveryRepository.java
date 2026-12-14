package kz.university.delivery.repository;

import kz.university.delivery.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findAllByOrderByCreatedAtDesc();
    List<Delivery> findByCustomer_EmailIgnoreCaseOrderByCreatedAtDesc(String email);
    Optional<Delivery> findByTrackingNumberIgnoreCase(String trackingNumber);
    boolean existsByTrackingNumberIgnoreCase(String trackingNumber);
}
