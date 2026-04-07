package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.DTO.UserDTO;
import org.yassine.project_pfe.Entities.Role;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserDTO> getAll() {
        return userRepository.findAll().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public UserDTO getById(Long id) {
        return toDTO(findById(id));
    }

    public List<UserDTO> getByRole(Role role) {
        return userRepository.findByRole(role).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public User create(User user) {
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findAll().stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    public boolean verifyPassword(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    public User update(Long id, User updated) {
        User existing = findById(id);
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setRole(updated.getRole());
        return userRepository.save(existing);
    }

    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public boolean updatePassword(String email, String newPassword) {
        User user = findByEmail(email);
        if (user == null) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public UserDTO toDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getPhone(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole() != null ? user.getRole().toString() : null
        );
    }

    public boolean isCurrentUser(Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String currentUserEmail = authentication.getName();
        User currentUser = findByEmail(currentUserEmail);
        return currentUser != null && currentUser.getId().equals(userId);
    }
}