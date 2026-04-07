package org.yassine.project_pfe.Repositories;

import org.yassine.project_pfe.Entities.Tour;
import org.yassine.project_pfe.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TourRepository extends JpaRepository<Tour, Long> {
    List<Tour> findByLandlord(User landlord);
    List<Tour> findByTenant(User tenant);
    List<Tour> findByDate(LocalDate date);
    List<Tour> findByLandlordAndDate(User landlord, LocalDate date);
    List<Tour> findByTenantAndDate(User tenant, LocalDate date);
}
