package org.yassine.project_pfe.DTO;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeaseResponseDTO {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double monthlyRent;
    private Double securityDeposit;
    private String status;
    private String paymentStatus;
    private Boolean tenantAccepted;
    private Boolean ownerAccepted;
    private Boolean adminValidated;
    private LocalDateTime createdAt;
    private String contractContent;
    
    // Property info - flat structure to avoid nesting
    private Long propertyId;
    private String propertyType;
    private String propertyAddress;
    private String propertyPhotos;
    
    // Tenant info
    private Long tenantId;
    private String tenantFirstName;
    private String tenantLastName;
    private String tenantEmail;
    
    // Owner info
    private Long ownerId;
    private String ownerFirstName;
    private String ownerLastName;
    private String ownerEmail;
}
