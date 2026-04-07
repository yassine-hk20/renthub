package org.yassine.project_pfe.Entities;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private String proof;
    private String state;

    @OneToOne
    @JoinColumn(name = "lease_id", nullable = false)
    private Lease lease;
}