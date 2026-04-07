package org.yassine.project_pfe.Entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String action; // PROPERTY_CREATED, PROPERTY_UPDATED, REQUEST_SUBMITTED, etc.

    @Column(length = 2000)
    private String description;

    private String entityType; // Property, RentalRequest, User, etc.
    private Long entityId;

    private LocalDateTime timestamp;
    private String ipAddress;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}
