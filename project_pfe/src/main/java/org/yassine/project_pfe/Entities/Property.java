package org.yassine.project_pfe.Entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "properties")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double size;
    private String type;
    private Double rent;
    private String address;
    private Boolean available;
    private String description;
    private Double averageRating;

    @Column(name = "photos", length = 2000)
    private String photos; // Comma-separated filenames

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"property", "user"})
    private List<Review> reviews;

    @ManyToOne
    @JoinColumn(name = "landlord_id", nullable = false)
    @JsonIgnoreProperties({"properties", "leases", "notifications"})
    private User landlord;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"property", "tenant", "owner", "rentalRequest"})
    private List<Lease> leases;
}