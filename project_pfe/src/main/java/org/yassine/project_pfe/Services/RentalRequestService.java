package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.DTO.RentalRequestDTO;
import org.yassine.project_pfe.Entities.*;
import org.yassine.project_pfe.Repositories.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RentalRequestService {

    private final RentalRequestRepository rentalRequestRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final LeaseRepository leaseRepository;
    private final AuditLogService auditLogService;

    public RentalRequest submitRequest(Long propertyId, Long tenantId, String message) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        RentalRequest request = new RentalRequest();
        request.setProperty(property);
        request.setTenant(tenant);
        request.setOwner(property.getLandlord());
        request.setMessage(message);
        request.setStatus(RentalRequest.RequestStatus.PENDING);
        request.setCreatedAt(LocalDateTime.now());

        RentalRequest saved = rentalRequestRepository.save(request);

        // Log the action
        auditLogService.logAction(
                tenant,
                "REQUEST_SUBMITTED",
                "Submitted rental request for property: " + property.getAddress(),
                "RentalRequest",
                saved.getId()
        );

        return saved;
    }

    public List<RentalRequest> getRequestsByTenant(Long tenantId) {
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        return rentalRequestRepository.findByTenant(tenant);
    }

    public List<RentalRequest> getRequestsByOwner(Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        return rentalRequestRepository.findByOwner(owner);
    }

    public RentalRequest acceptRequest(Long requestId, Long ownerId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Only the property owner can accept requests");
        }

        // Check if property is already rented
        if (!request.getProperty().getAvailable()) {
            throw new RuntimeException("This property is already rented");
        }

        request.setStatus(RentalRequest.RequestStatus.ACCEPTED);
        request.setRespondedAt(LocalDateTime.now());
        RentalRequest saved = rentalRequestRepository.save(request);

        // Update property availability
        Property property = request.getProperty();
        property.setAvailable(false);
        propertyRepository.save(property);

        // Create lease
        Lease lease = new Lease();
        lease.setProperty(property);
        lease.setTenant(request.getTenant());
        lease.setOwner(request.getOwner());
        lease.setRentalRequest(saved);
        lease.setStartDate(LocalDate.now());
        lease.setEndDate(LocalDate.now().plusYears(1));
        lease.setMonthlyRent(property.getRent());
        lease.setSecurityDeposit(property.getRent() * 2);
        lease.setStatus(Lease.LeaseStatus.DRAFT);
        lease.setPaymentStatus(Lease.PaymentStatus.PENDING);
        leaseRepository.save(lease);

        // Log the action
        auditLogService.logAction(
                request.getOwner(),
                "REQUEST_ACCEPTED",
                "Accepted rental request from " + request.getTenant().getFirstName(),
                "RentalRequest",
                saved.getId()
        );

        return saved;
    }

    public RentalRequest rejectRequest(Long requestId, Long ownerId) {
        RentalRequest request = rentalRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Only the property owner can reject requests");
        }

        request.setStatus(RentalRequest.RequestStatus.REJECTED);
        request.setRespondedAt(LocalDateTime.now());
        RentalRequest saved = rentalRequestRepository.save(request);

        // Log the action
        auditLogService.logAction(
                request.getOwner(),
                "REQUEST_REJECTED",
                "Rejected rental request from " + request.getTenant().getFirstName(),
                "RentalRequest",
                saved.getId()
        );

        return saved;
    }

    public List<RentalRequestDTO> getRequestDTOsByTenant(Long tenantId) {
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        return rentalRequestRepository.findByTenant(tenant).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<RentalRequestDTO> getRequestDTOsByOwner(Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        return rentalRequestRepository.findByOwner(owner).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public RentalRequestDTO toDTO(RentalRequest request) {
        RentalRequestDTO dto = new RentalRequestDTO();
        dto.setId(request.getId());
        dto.setMessage(request.getMessage());
        dto.setStatus(request.getStatus() != null ? request.getStatus().name() : null);
        dto.setCreatedAt(request.getCreatedAt());
        dto.setRespondedAt(request.getRespondedAt());
        
        if (request.getProperty() != null) {
            dto.setPropertyId(request.getProperty().getId());
            dto.setPropertyAddress(request.getProperty().getAddress());
            dto.setPropertyType(request.getProperty().getType());
        }
        
        if (request.getTenant() != null) {
            dto.setTenantId(request.getTenant().getId());
            dto.setTenantFirstName(request.getTenant().getFirstName());
            dto.setTenantLastName(request.getTenant().getLastName());
            dto.setTenantEmail(request.getTenant().getEmail());
        }
        
        if (request.getOwner() != null) {
            dto.setOwnerId(request.getOwner().getId());
            dto.setOwnerFirstName(request.getOwner().getFirstName());
            dto.setOwnerLastName(request.getOwner().getLastName());
        }
        
        return dto;
    }
}
