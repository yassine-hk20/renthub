package org.yassine.project_pfe.Repositories;

import org.yassine.project_pfe.Entities.Lease;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Entities.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaseRepository extends JpaRepository<Lease, Long> {
    List<Lease> findByTenant(User tenant);
    List<Lease> findByOwner(User owner);
    List<Lease> findByProperty(Property property);
    Optional<Lease> findByPropertyAndTenant(Property property, User tenant);
    List<Lease> findByTenantId(Long tenantId);
    List<Lease> findByOwnerId(Long ownerId);
    List<Lease> findByStatus(Lease.LeaseStatus status);
    List<Lease> findByPaymentStatus(Lease.PaymentStatus paymentStatus);
    List<Lease> findByEndDateBefore(LocalDate date);
    List<Lease> findByEndDateBeforeAndStatus(LocalDate date, Lease.LeaseStatus status);
    List<Lease> findByEndDateBetweenAndStatus(LocalDate start, LocalDate end, Lease.LeaseStatus status);
}
