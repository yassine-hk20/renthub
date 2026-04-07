package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.DTO.ReviewDTO;
import org.yassine.project_pfe.Entities.Property;
import org.yassine.project_pfe.Entities.Review;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.PropertyRepository;
import org.yassine.project_pfe.Repositories.ReviewRepository;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final PropertyService propertyService;

    public List<ReviewDTO> getReviewsByProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        return reviewRepository.findByProperty(property).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ReviewDTO createReview(Long propertyId, Long userId, ReviewDTO dto) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Review review = new Review();
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review.setProperty(property);
        review.setUser(user);
        
        Review saved = reviewRepository.save(review);
        
        // Update average rating
        updateAverageRating(property);
        
        return toDTO(saved);
    }

    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        Property property = review.getProperty();
        reviewRepository.delete(review);
        
        // Update average rating
        updateAverageRating(property);
    }

    private void updateAverageRating(Property property) {
        List<Review> reviews = reviewRepository.findByProperty(property);
        if (!reviews.isEmpty()) {
            double avg = reviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);
            property.setAverageRating(avg);
            propertyRepository.save(property);
        }
    }

    private ReviewDTO toDTO(Review review) {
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
