package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.DTO.TourDTO;
import org.yassine.project_pfe.Entities.Tour;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.TourRepository;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TourService {

    private final TourRepository tourRepository;
    private final UserRepository userRepository;

    public List<TourDTO> getAll() {
        return tourRepository.findAll().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public TourDTO getById(Long id) {
        return toDTO(findById(id));
    }

    public List<TourDTO> getByLandlord(Long landlordId) {
        User landlord = userRepository.findById(landlordId)
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        return tourRepository.findByLandlord(landlord).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<TourDTO> getByTenant(Long tenantId) {
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        return tourRepository.findByTenant(tenant).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<TourDTO> getByDate(LocalDate date) {
        return tourRepository.findByDate(date).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public TourDTO create(TourDTO dto) {
        User landlord = userRepository.findById(dto.getLandlordId())
                .orElseThrow(() -> new RuntimeException("Landlord not found"));
        User tenant = userRepository.findById(dto.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        Tour tour = new Tour();
        tour.setDate(dto.getDate());
        tour.setTime(dto.getTime());
        tour.setLandlord(landlord);
        tour.setTenant(tenant);
        return toDTO(tourRepository.save(tour));
    }

    public TourDTO update(Long id, TourDTO dto) {
        Tour existing = findById(id);
        existing.setDate(dto.getDate());
        existing.setTime(dto.getTime());
        return toDTO(tourRepository.save(existing));
    }

    public void delete(Long id) {
        tourRepository.deleteById(id);
    }

    private Tour findById(Long id) {
        return tourRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tour not found with id: " + id));
    }

    private TourDTO toDTO(Tour tour) {
        return new TourDTO(
                tour.getId(),
                tour.getDate(),
                tour.getTime(),
                tour.getLandlord().getId(),
                tour.getLandlord().getFirstName() + " " + tour.getLandlord().getLastName(),
                tour.getTenant().getId(),
                tour.getTenant().getFirstName() + " " + tour.getTenant().getLastName()
        );
    }

    public boolean isTourParticipant(Long tourId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String currentUserEmail = authentication.getName();
        User currentUser = userRepository.findByEmail(currentUserEmail).orElse(null);
        if (currentUser == null) {
            return false;
        }
        Tour tour = tourRepository.findById(tourId).orElse(null);
        if (tour == null) {
            return false;
        }
        return currentUser.getId().equals(tour.getTenant().getId()) ||
               currentUser.getId().equals(tour.getLandlord().getId());
    }
}