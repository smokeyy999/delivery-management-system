package kz.university.delivery.service;

import kz.university.delivery.dto.CourierAssignRequest;
import kz.university.delivery.dto.DeliveryCreateRequest;
import kz.university.delivery.dto.DeliveryResponse;
import kz.university.delivery.dto.DeliveryStatusRequest;
import kz.university.delivery.dto.DeliveryUpdateRequest;
import kz.university.delivery.entity.Courier;
import kz.university.delivery.entity.Customer;
import kz.university.delivery.entity.Delivery;
import kz.university.delivery.entity.DeliveryStatus;
import kz.university.delivery.exception.ResourceNotFoundException;
import kz.university.delivery.repository.CourierRepository;
import kz.university.delivery.repository.CustomerRepository;
import kz.university.delivery.repository.DeliveryRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final CustomerRepository customerRepository;
    private final CourierRepository courierRepository;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           CustomerRepository customerRepository,
                           CourierRepository courierRepository) {
        this.deliveryRepository = deliveryRepository;
        this.customerRepository = customerRepository;
        this.courierRepository = courierRepository;
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> findAllVisibleTo(String username, boolean admin) {
        List<Delivery> deliveries = admin
                ? deliveryRepository.findAllByOrderByCreatedAtDesc()
                : deliveryRepository.findByCustomer_EmailIgnoreCaseOrderByCreatedAtDesc(username);
        return deliveries.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DeliveryResponse findVisibleById(Long id, String username, boolean admin) {
        Delivery delivery = findDelivery(id);
        checkOwner(delivery, username, admin);
        return toResponse(delivery);
    }

    @Transactional(readOnly = true)
    public DeliveryResponse findByTrackingNumber(String trackingNumber) {
        Delivery delivery = deliveryRepository.findByTrackingNumberIgnoreCase(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Көрсетілген tracking нөмірі бойынша жеткізілім табылмады: " + trackingNumber));
        return toResponse(delivery);
    }

    @Transactional
    public DeliveryResponse create(DeliveryCreateRequest request, String username, boolean admin) {
        String customerEmail = admin && request.customerEmail() != null && !request.customerEmail().isBlank()
                ? request.customerEmail()
                : username;
        Customer customer = customerRepository.findByEmailIgnoreCase(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Көрсетілген электрондық пошта бойынша клиент табылмады: " + customerEmail));

        Delivery delivery = new Delivery();
        delivery.setTrackingNumber(generateTrackingNumber());
        delivery.setOriginAddress(request.originAddress().trim());
        delivery.setDestinationAddress(request.destinationAddress().trim());
        delivery.setEstimatedDeliveryDate(request.estimatedDeliveryDate());
        delivery.setStatus(DeliveryStatus.CREATED);
        delivery.setCustomer(customer);
        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional
    public DeliveryResponse update(Long id, DeliveryUpdateRequest request) {
        Delivery delivery = findDelivery(id);
        delivery.setOriginAddress(request.originAddress().trim());
        delivery.setDestinationAddress(request.destinationAddress().trim());
        delivery.setEstimatedDeliveryDate(request.estimatedDeliveryDate());
        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional
    public DeliveryResponse updateStatus(Long id, DeliveryStatusRequest request) {
        Delivery delivery = findDelivery(id);
        delivery.setStatus(request.status());
        if (request.status() == DeliveryStatus.DELIVERED || request.status() == DeliveryStatus.CANCELLED) {
            if (delivery.getCourier() != null) {
                delivery.getCourier().setAvailable(true);
            }
        }
        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional
    public DeliveryResponse assignCourier(Long id, CourierAssignRequest request) {
        Delivery delivery = findDelivery(id);
        Courier courier = courierRepository.findById(request.courierId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Көрсетілген ID бойынша курьер табылмады: " + request.courierId()));
        if (!courier.isAvailable()) {
            throw new IllegalArgumentException("Курьер қазір қолжетімсіз.");
        }
        if (delivery.getCourier() != null) {
            delivery.getCourier().setAvailable(true);
        }
        courier.setAvailable(false);
        delivery.setCourier(courier);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional
    public void delete(Long id) {
        Delivery delivery = findDelivery(id);
        if (delivery.getCourier() != null) {
            delivery.getCourier().setAvailable(true);
        }
        deliveryRepository.delete(delivery);
    }

    private Delivery findDelivery(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Көрсетілген ID бойынша жеткізілім табылмады: " + id));
    }

    private void checkOwner(Delivery delivery, String username, boolean admin) {
        if (!admin && !delivery.getCustomer().getEmail().equalsIgnoreCase(username)) {
            throw new AccessDeniedException("Бұл жеткізілім басқа клиентке тиесілі.");
        }
    }

    private String generateTrackingNumber() {
        String trackingNumber;
        do {
            trackingNumber = "DEL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (deliveryRepository.existsByTrackingNumberIgnoreCase(trackingNumber));
        return trackingNumber;
    }

    private DeliveryResponse toResponse(Delivery delivery) {
        return new DeliveryResponse(
                delivery.getId(),
                delivery.getTrackingNumber(),
                delivery.getOriginAddress(),
                delivery.getDestinationAddress(),
                delivery.getStatus(),
                delivery.getCreatedAt(),
                delivery.getEstimatedDeliveryDate(),
                delivery.getCustomer().getFullName(),
                delivery.getCustomer().getEmail(),
                delivery.getCourier() == null ? null : delivery.getCourier().getFullName()
        );
    }
}
