package org.yassine.project_pfe.Repositories;

import org.yassine.project_pfe.Entities.Property;
import org.yassine.project_pfe.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByLandlord(User landlord);
    List<Property> findByAvailable(Boolean available);
    List<Property> findByType(String type);
    List<Property> findByLandlordAndAvailable(User landlord, Boolean available);
}
