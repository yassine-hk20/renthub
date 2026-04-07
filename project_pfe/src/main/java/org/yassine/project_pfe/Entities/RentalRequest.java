package org.yassine.project_pfe.Entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "rental_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RentalRequest {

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

    @Column(length = 1000)
    private String message; // Message from tenant to owner

    @Enumerated(EnumType.STRING)
    private RequestStatus status; // PENDING, ACCEPTED, REJECTED

    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = RequestStatus.PENDING;
    }

    public enum RequestStatus {
        PENDING,
        ACCEPTED,
        REJECTED
    }
}
