package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yassine.project_pfe.DTO.PropertyDTO;
import org.yassine.project_pfe.DTO.ReviewDTO;
import org.yassine.project_pfe.Entities.Property;
import org.yassine.project_pfe.Entities.Review;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.PropertyRepository;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<PropertyDTO> getAll() {
        return propertyRepository.findAll().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PropertyDTO getById(Long id) {
        return toDTO(findById(id));
    }

    @Transactional(readOnly = true)
    public List<PropertyDTO> getAvailable() {
        return propertyRepository.findByAvailable(true).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PropertyDTO> getByLandlord(Long landlordId) {
        User landlord = userRepository.findById(landlordId)
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        return propertyRepository.findByLandlord(landlord).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public PropertyDTO create(PropertyDTO dto) {
        User landlord = userRepository.findById(dto.getLandlordId())
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        Property property = new Property();
        property.setSize(dto.getSize());
        property.setType(dto.getType());
        property.setRent(dto.getRent());
        property.setAddress(dto.getAddress());
        property.setAvailable(dto.getAvailable());
        property.setDescription(dto.getDescription());
        property.setPhotos(dto.getPhotos() != null ? dto.getPhotos() : "");
        property.setAverageRating(0.0);
        property.setLandlord(landlord);
        return toDTO(propertyRepository.save(property));
    }

    public PropertyDTO update(Long id, PropertyDTO dto) {
        Property existing = findById(id);
        existing.setSize(dto.getSize());
        existing.setType(dto.getType());
        existing.setRent(dto.getRent());
        existing.setAddress(dto.getAddress());
        existing.setAvailable(dto.getAvailable());
        existing.setDescription(dto.getDescription());
        existing.setPhotos(dto.getPhotos());
        return toDTO(propertyRepository.save(existing));
    }

    public void delete(Long id) {
        propertyRepository.deleteById(id);
    }

    private Property findById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));
    }

    private PropertyDTO toDTO(Property p) {
        List<ReviewDTO> reviewDTOs = new ArrayList<>();
        if (p.getReviews() != null) {
            reviewDTOs = p.getReviews().stream()
                    .map(this::toReviewDTO)
                    .collect(Collectors.toList());
        }
        return new PropertyDTO(
                p.getId(), 
                p.getSize(), 
                p.getType(), 
                p.getRent(),
                p.getAddress(), 
                p.getAvailable(), 
                p.getDescription(),
                p.getAverageRating(),
                p.getPhotos(),
                reviewDTOs,
                p.getLandlord().getId(),
                p.getLandlord().getFirstName() + " " + p.getLandlord().getLastName()
        );
    }
    
    private ReviewDTO toReviewDTO(Review review) {
        return new ReviewDTO(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getProperty().getId(),
                review.getUser().getId(),
                review.getUser().getFirstName() + " " + review.getUser().getLastName(),
                review.getCreatedAt()
        );
    }
}