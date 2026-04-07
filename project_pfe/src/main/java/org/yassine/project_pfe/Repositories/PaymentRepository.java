package org.yassine.project_pfe.Repositories;

import org.yassine.project_pfe.Entities.Payment;
import org.yassine.project_pfe.Entities.Lease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByLease(Lease lease);
    List<Payment> findByState(String state);
    List<Payment> findByType(String type);
    List<Payment> findByStateAndType(String state, String type);
}
