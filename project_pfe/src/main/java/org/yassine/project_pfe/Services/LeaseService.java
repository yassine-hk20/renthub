package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yassine.project_pfe.DTO.LeaseResponseDTO;
import org.yassine.project_pfe.Entities.*;
import org.yassine.project_pfe.Repositories.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaseService {

    private final LeaseRepository leaseRepository;
    private final RentalRequestRepository rentalRequestRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public Lease generateContract(Long rentalRequestId) {
        RentalRequest request = rentalRequestRepository.findById(rentalRequestId)
                .orElseThrow(() -> new RuntimeException("Rental request not found"));
        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusYears(1);
        
        Lease lease = new Lease();
        lease.setProperty(request.getProperty());
        lease.setTenant(request.getTenant());
        lease.setOwner(request.getOwner());
        lease.setRentalRequest(request);
        lease.setStartDate(startDate);
        lease.setEndDate(endDate);
        lease.setMonthlyRent(request.getProperty().getRent());
        lease.setSecurityDeposit(request.getProperty().getRent() * 2);
        lease.setStatus(Lease.LeaseStatus.DRAFT);
        
        String contractHtml = generateContractHtml(lease);
        lease.setContractContent(contractHtml);
        
        Lease saved = leaseRepository.save(lease);
        
        auditLogService.logAction(
            request.getOwner(),
            "CONTRACT_GENERATED",
            "Generated lease contract",
            "Lease",
            saved.getId()
        );
        
        return saved;
    }

    private String generateContractHtml(Lease lease) {
        return String.format("""
            <div style="font-family: Arial, sans-serif; max-width: 800px; margin: 0 auto; padding: 20px;">
                <h1 style="text-align: center; color: #333; border-bottom: 2px solid #7c3aed; padding-bottom: 10px;">
                    LEASE AGREEMENT
                </h1>
                
                <div style="margin: 20px 0; padding: 15px; background: #f3f4f6; border-radius: 8px;">
                    <h3 style="color: #7c3aed; margin-top: 0;">Property Details</h3>
                    <p><strong>Type:</strong> %s</p>
                    <p><strong>Address:</strong> %s</p>
                </div>
                
                <div style="margin: 20px 0; padding: 15px; background: #f3f4f6; border-radius: 8px;">
                    <h3 style="color: #7c3aed; margin-top: 0;">Landlord (Owner)</h3>
                    <p><strong>Name:</strong> %s %s</p>
                    <p><strong>Email:</strong> %s</p>
                </div>
                
                <div style="margin: 20px 0; padding: 15px; background: #f3f4f6; border-radius: 8px;">
                    <h3 style="color: #7c3aed; margin-top: 0;">Tenant</h3>
                    <p><strong>Name:</strong> %s %s</p>
                    <p><strong>Email:</strong> %s</p>
                </div>
                
                <div style="margin: 20px 0; padding: 15px; background: #f3f4f6; border-radius: 8px;">
                    <h3 style="color: #7c3aed; margin-top: 0;">Lease Terms</h3>
                    <p><strong>Start Date:</strong> %s</p>
                    <p><strong>End Date:</strong> %s</p>
                    <p><strong>Monthly Rent:</strong> $%.2f</p>
                    <p><strong>Security Deposit:</strong> $%.2f</p>
                </div>
                
                <div style="margin: 20px 0; padding: 15px; background: #fef3c7; border-radius: 8px; border-left: 4px solid #f59e0b;">
                    <h3 style="color: #92400e; margin-top: 0;">Terms & Conditions</h3>
                    <p>This lease agreement is binding once signed by both parties. The tenant agrees to:</p>
                    <ul>
                        <li>Pay rent on time by the due date each month</li>
                        <li>Maintain the property in good condition</li>
                        <li>Not sublet the property without written consent</li>
                        <li>Follow all building rules and regulations</li>
                        <li>Provide 30 days notice before vacating</li>
                    </ul>
                </div>
                
                <div style="margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd;">
                    <p style="text-align: center; color: #666; font-size: 12px;">
                        This contract was generated on %s<br>
                        Lease ID: %d
                    </p>
                </div>
            </div>
            """,
            lease.getProperty().getType(),
            lease.getProperty().getAddress(),
            lease.getOwner().getFirstName(), lease.getOwner().getLastName(),
            lease.getOwner().getEmail(),
            lease.getTenant().getFirstName(), lease.getTenant().getLastName(),
            lease.getTenant().getEmail(),
            lease.getStartDate(), lease.getEndDate(),
            lease.getMonthlyRent(), lease.getSecurityDeposit(),
            LocalDateTime.now().toLocalDate(),
            lease.getId()
        );
    }

    @Transactional
    public Lease sendToTenant(Long leaseId, Long ownerId) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        
        if (!lease.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Only the owner can send the contract");
        }
        
        lease.setStatus(Lease.LeaseStatus.SENT_TO_TENANT);
        lease.setOwnerAccepted(true);
        lease.setOwnerAcceptedAt(LocalDateTime.now());
        
        return leaseRepository.save(lease);
    }

    @Transactional
    public LeaseResponseDTO updateLeaseDates(Long leaseId, Long ownerId, LocalDate startDate) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        
        if (!lease.getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Only the owner can update lease dates");
        }
        
        // Update dates - end date is 1 year after start date
        lease.setStartDate(startDate);
        lease.setEndDate(startDate.plusYears(1));
        
        // Regenerate contract content with new dates
        lease.setContractContent(generateContractHtml(lease));
        
        Lease saved = leaseRepository.save(lease);
        initializeAndDetach(saved);
        return toResponseDTO(saved);
    }

    @Transactional
    public Lease tenantAcceptContract(Long leaseId, Long tenantId, String signature) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        
        if (!lease.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Only the tenant can accept this contract");
        }
        
        lease.setTenantAccepted(true);
        lease.setTenantAcceptedAt(LocalDateTime.now());
        lease.setTenantSignature(signature);
        lease.setStatus(Lease.LeaseStatus.TENANT_ACCEPTED);
        
        return leaseRepository.save(lease);
    }

    @Transactional
    public Lease ownerConfirmPayment(Long leaseId, Long ownerId, String proofUrl, String comment) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        
        lease.setPaymentProofUrl(proofUrl);
        lease.setPaymentComment(comment);
        lease.setPaymentConfirmedAt(LocalDateTime.now());
        lease.setPaymentStatus(Lease.PaymentStatus.CONFIRMED_BY_OWNER);
        lease.setStatus(Lease.LeaseStatus.OWNER_CONFIRMED_PAYMENT);
        
        return leaseRepository.save(lease);
    }

    @Transactional
    public Lease adminValidatePayment(Long leaseId, Long adminId, boolean approved, String comment) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        
        lease.setAdminValidated(approved);
        lease.setAdminValidationComment(comment);
        lease.setAdminValidatedAt(LocalDateTime.now());
        lease.setAdminId(adminId);
        
        if (approved) {
            lease.setPaymentStatus(Lease.PaymentStatus.VALIDATED_BY_ADMIN);
            lease.setStatus(Lease.LeaseStatus.ACTIVE);
            Property property = lease.getProperty();
            property.setAvailable(false);
        } else {
            lease.setPaymentStatus(Lease.PaymentStatus.REJECTED);
            lease.setStatus(Lease.LeaseStatus.REJECTED);
        }
        
        return leaseRepository.save(lease);
    }

    @Transactional
    public Lease submitRenewalDecision(Long leaseId, Long tenantId, boolean renew) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        
        if (renew) {
            lease.setRenewalStatus(Lease.RenewalStatus.RENEWED);
            lease.setEndDate(lease.getEndDate().plusYears(1));
            lease.setStatus(Lease.LeaseStatus.ACTIVE);
        } else {
            lease.setRenewalStatus(Lease.RenewalStatus.TERMINATED);
            lease.setTerminationNoticeDate(LocalDateTime.now());
            lease.setNoticePeriodEndDate(LocalDate.now().plusWeeks(1));
            lease.setStatus(Lease.LeaseStatus.TERMINATION_NOTICE);
        }
        
        return leaseRepository.save(lease);
    }

    public List<Lease> getLeasesByTenant(Long tenantId) {
        List<Lease> leases = leaseRepository.findByTenantId(tenantId);
        leases.forEach(this::initializeAndDetach);
        return leases;
    }

    public List<Lease> getLeasesByOwner(Long ownerId) {
        List<Lease> leases = leaseRepository.findByOwnerId(ownerId);
        leases.forEach(this::initializeAndDetach);
        return leases;
    }

    @Transactional(readOnly = true)
    public List<LeaseResponseDTO> getLeaseDTOsByTenant(Long tenantId) {
        List<Lease> leases = leaseRepository.findByTenantId(tenantId);
        leases.forEach(this::initializeAndDetach);
        return leases.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaseResponseDTO> getLeaseDTOsByOwner(Long ownerId) {
        List<Lease> leases = leaseRepository.findByOwnerId(ownerId);
        leases.forEach(this::initializeAndDetach);
        return leases.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private LeaseResponseDTO toResponseDTO(Lease lease) {
        LeaseResponseDTO dto = new LeaseResponseDTO();
        dto.setId(lease.getId());
        dto.setStartDate(lease.getStartDate());
        dto.setEndDate(lease.getEndDate());
        dto.setMonthlyRent(lease.getMonthlyRent());
        dto.setSecurityDeposit(lease.getSecurityDeposit());
        dto.setStatus(lease.getStatus() != null ? lease.getStatus().name() : null);
        dto.setPaymentStatus(lease.getPaymentStatus() != null ? lease.getPaymentStatus().name() : null);
        dto.setTenantAccepted(lease.getTenantAccepted());
        dto.setOwnerAccepted(lease.getOwnerAccepted());
        dto.setAdminValidated(lease.getAdminValidated());
        dto.setCreatedAt(lease.getCreatedAt());
        dto.setContractContent(lease.getContractContent());
        
        // Handle null properties safely
        if (lease.getProperty() != null) {
            dto.setPropertyId(lease.getProperty().getId());
            dto.setPropertyType(lease.getProperty().getType());
            dto.setPropertyAddress(lease.getProperty().getAddress());
            dto.setPropertyPhotos(lease.getProperty().getPhotos());
        } else {
            dto.setPropertyId(null);
            dto.setPropertyType(null);
            dto.setPropertyAddress(null);
            dto.setPropertyPhotos(null);
        }
        
        if (lease.getTenant() != null) {
            dto.setTenantId(lease.getTenant().getId());
            dto.setTenantFirstName(lease.getTenant().getFirstName());
            dto.setTenantLastName(lease.getTenant().getLastName());
            dto.setTenantEmail(lease.getTenant().getEmail());
        } else {
            dto.setTenantId(null);
            dto.setTenantFirstName(null);
            dto.setTenantLastName(null);
            dto.setTenantEmail(null);
        }
        
        if (lease.getOwner() != null) {
            dto.setOwnerId(lease.getOwner().getId());
            dto.setOwnerFirstName(lease.getOwner().getFirstName());
            dto.setOwnerLastName(lease.getOwner().getLastName());
            dto.setOwnerEmail(lease.getOwner().getEmail());
        } else {
            dto.setOwnerId(null);
            dto.setOwnerFirstName(null);
            dto.setOwnerLastName(null);
            dto.setOwnerEmail(null);
        }
        
        return dto;
    }

    private void initializeAndDetach(Lease lease) {
        // Initialize lazy collections to avoid LazyInitializationException
        if (lease.getProperty() != null) {
            lease.getProperty().getId(); // trigger initialization
        }
        if (lease.getTenant() != null) {
            lease.getTenant().getId();
        }
        if (lease.getOwner() != null) {
            lease.getOwner().getId();
        }
        if (lease.getRentalRequest() != null) {
            lease.getRentalRequest().getId();
        }
    }

    public List<Lease> getPendingPaymentsForAdmin() {
        return leaseRepository.findByPaymentStatus(Lease.PaymentStatus.CONFIRMED_BY_OWNER);
    }

    @Transactional(readOnly = true)
    public List<LeaseResponseDTO> getPendingPaymentsForAdminDTO() {
        List<Lease> leases = leaseRepository.findByPaymentStatus(Lease.PaymentStatus.CONFIRMED_BY_OWNER);
        leases.forEach(this::initializeAndDetach);
        return leases.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public Lease getLeaseById(Long leaseId) {
        return leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
    }

    @Transactional(readOnly = true)
    public LeaseResponseDTO getLeaseDTOById(Long leaseId) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        initializeAndDetach(lease);
        return toResponseDTO(lease);
    }

    public boolean isLeaseParticipant(Long leaseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String currentUserEmail = authentication.getName();
        User currentUser = userRepository.findByEmail(currentUserEmail).orElse(null);
        if (currentUser == null) {
            return false;
        }
        Lease lease = leaseRepository.findById(leaseId).orElse(null);
        if (lease == null) {
            return false;
        }
        return currentUser.getId().equals(lease.getTenant().getId()) ||
               currentUser.getId().equals(lease.getOwner().getId());
    }
}
