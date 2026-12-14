package kz.university.delivery.controller;

import jakarta.validation.Valid;
import kz.university.delivery.dto.CourierAssignRequest;
import kz.university.delivery.dto.DeliveryCreateRequest;
import kz.university.delivery.dto.DeliveryResponse;
import kz.university.delivery.dto.DeliveryStatusRequest;
import kz.university.delivery.dto.DeliveryUpdateRequest;
import kz.university.delivery.service.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping
    public List<DeliveryResponse> findAll(Authentication authentication) {
        return deliveryService.findAllVisibleTo(authentication.getName(), isAdmin(authentication));
    }

    @GetMapping("/{id}")
    public DeliveryResponse findById(@PathVariable Long id, Authentication authentication) {
        return deliveryService.findVisibleById(id, authentication.getName(), isAdmin(authentication));
    }

    @GetMapping("/tracking/{trackingNumber}")
    public DeliveryResponse findByTrackingNumber(@PathVariable String trackingNumber) {
        return deliveryService.findByTrackingNumber(trackingNumber);
    }

    @PostMapping
    public ResponseEntity<DeliveryResponse> create(@Valid @RequestBody DeliveryCreateRequest request,
                                                   Authentication authentication) {
        DeliveryResponse response = deliveryService.create(
                request, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DeliveryResponse update(@PathVariable Long id,
                                   @Valid @RequestBody DeliveryUpdateRequest request) {
        return deliveryService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public DeliveryResponse updateStatus(@PathVariable Long id,
                                         @Valid @RequestBody DeliveryStatusRequest request) {
        return deliveryService.updateStatus(id, request);
    }

    @PatchMapping("/{id}/courier")
    @PreAuthorize("hasRole('ADMIN')")
    public DeliveryResponse assignCourier(@PathVariable Long id,
                                          @Valid @RequestBody CourierAssignRequest request) {
        return deliveryService.assignCourier(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deliveryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
