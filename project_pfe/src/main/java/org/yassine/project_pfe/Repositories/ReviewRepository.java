package org.yassine.project_pfe.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yassine.project_pfe.Entities.Review;
import org.yassine.project_pfe.Entities.Property;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProperty(Property property);
    List<Review> findByPropertyId(Long propertyId);
}
