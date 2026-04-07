package org.yassine.project_pfe.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LeaseDTO {
    private Long leaseId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean termination;
    private Long tenantId;
    private String tenantName;
    private Long propertyId;
    private String propertyAddress;
    private String propertyType;
    private String propertyPhotos;
    private Double monthlyRent;
    private Double securityDeposit;
    private String status;
    private String paymentStatus;
    private Boolean tenantAccepted;
    private Boolean adminValidated;
    private LocalDateTime createdAt;
}
