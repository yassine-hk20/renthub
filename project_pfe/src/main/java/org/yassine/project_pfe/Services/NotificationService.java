package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.DTO.NotificationDTO;
import org.yassine.project_pfe.Entities.Notification;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.NotificationRepository;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public List<NotificationDTO> getAll() {
        return notificationRepository.findAll().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public NotificationDTO getById(Long id) {
        return toDTO(findById(id));
    }

    public List<NotificationDTO> getByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return notificationRepository.findByUser(user).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<NotificationDTO> getByType(String type) {
        return notificationRepository.findByType(type).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public NotificationDTO update(Long id, NotificationDTO dto) {
        Notification existing = findById(id);
        existing.setContent(dto.getContent());
        existing.setTitle(dto.getTitle());
        existing.setType(dto.getType());
        return toDTO(notificationRepository.save(existing));
    }

    public NotificationDTO create(NotificationDTO dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Notification notification = new Notification();
        notification.setContent(dto.getContent());
        notification.setTitle(dto.getTitle());
        notification.setType(dto.getType());
        notification.setUser(user);
        return toDTO(notificationRepository.save(notification));
    }

    public void delete(Long id) {
        notificationRepository.deleteById(id);
    }

    private Notification findById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
    }

    private NotificationDTO toDTO(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getContent(),
                notification.getTitle(),
                notification.getType(),
                notification.getUser().getId(),
                notification.getUser().getFirstName() + " " + notification.getUser().getLastName()
        );
    }

    public boolean isNotificationOwner(Long notificationId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String currentUserEmail = authentication.getName();
        User currentUser = userRepository.findByEmail(currentUserEmail).orElse(null);
        if (currentUser == null) {
            return false;
        }
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification == null || notification.getUser() == null) {
            return false;
        }
        return currentUser.getId().equals(notification.getUser().getId());
    }
}