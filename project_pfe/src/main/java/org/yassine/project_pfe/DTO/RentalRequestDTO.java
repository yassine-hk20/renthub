package org.yassine.project_pfe.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RentalRequestDTO {
    private Long id;
    private Long propertyId;
    private String propertyAddress;
    private String propertyType;
    private Long tenantId;
    private String tenantFirstName;
    private String tenantLastName;
    private String tenantEmail;
    private Long ownerId;
    private String ownerFirstName;
    private String ownerLastName;
    private String message;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;
}
