package org.yassine.project_pfe.Entities;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "leases")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Lease {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "property_id", nullable = false)
    @JsonIgnoreProperties({"reviews", "leases", "landlord"})
    private Property property;

    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    @JsonIgnoreProperties({"reviews", "properties", "managedProperties", "sentRequests", "receivedRequests", "leases", "notifications"})
    private User tenant;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonIgnoreProperties({"reviews", "properties", "managedProperties", "sentRequests", "receivedRequests", "leases", "notifications"})
    private User owner;

    @OneToOne
    @JoinColumn(name = "rental_request_id")
    @JsonIgnoreProperties({"property", "tenant", "owner"})
    private RentalRequest rentalRequest;

    // Contract fields
    private LocalDate startDate;
    private LocalDate endDate;
    private Double monthlyRent;
    private Double securityDeposit;
    
    @Column(length = 5000)
    private String contractContent; // HTML content of generated contract
    
    private String contractPdfUrl; // Path to generated PDF
    
    @Enumerated(EnumType.STRING)
    private LeaseStatus status;
    
    // Digital signature fields
    private Boolean tenantAccepted;
    private LocalDateTime tenantAcceptedAt;
    private String tenantSignature; // Simple text or hash
    
    private Boolean ownerAccepted;
    private LocalDateTime ownerAcceptedAt;
    
    // Payment tracking
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;
    
    private String paymentProofUrl;
    private String paymentComment;
    private LocalDateTime paymentConfirmedAt;
    
    // Admin validation
    private Boolean adminValidated;
    private String adminValidationComment;
    private LocalDateTime adminValidatedAt;
    private Long adminId;

    // Renewal/Termination
    @Enumerated(EnumType.STRING)
    private RenewalStatus renewalStatus;
    
    private LocalDateTime terminationNoticeDate;
    private LocalDate noticePeriodEndDate; // 1 week after termination notice
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = LeaseStatus.DRAFT;
        paymentStatus = PaymentStatus.PENDING;
        renewalStatus = RenewalStatus.NONE;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum LeaseStatus {
        DRAFT,              // Contract generated, waiting for owner to send
        SENT_TO_TENANT,     // Owner sent to tenant
        TENANT_ACCEPTED,    // Tenant accepted, waiting for payment
        OWNER_CONFIRMED_PAYMENT, // Owner confirmed payment, waiting for admin
        ADMIN_VALIDATED,    // Admin validated payment
        ACTIVE,             // Lease is active
        EXPIRING,           // Within 7 days of end date
        TERMINATION_NOTICE, // Tenant gave termination notice
        RENEWED,            // Lease was renewed
        EXPIRED,            // Lease ended
        REJECTED            // Rejected at any stage
    }

    public enum PaymentStatus {
        PENDING,
        CONFIRMED_BY_OWNER,
        VALIDATED_BY_ADMIN,
        REJECTED
    }

    public enum RenewalStatus {
        NONE,
        PENDING_DECISION,
        RENEWED,
        TERMINATED
    }
}
