package org.yassine.project_pfe.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yassine.project_pfe.Entities.RentalRequest;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Entities.Property;

import java.util.List;

@Repository
public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {
    List<RentalRequest> findByTenant(User tenant);
    List<RentalRequest> findByOwner(User owner);
    List<RentalRequest> findByProperty(Property property);
    List<RentalRequest> findByTenantId(Long tenantId);
    List<RentalRequest> findByOwnerId(Long ownerId);
    List<RentalRequest> findByPropertyId(Long propertyId);
}
