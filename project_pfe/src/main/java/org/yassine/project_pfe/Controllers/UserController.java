package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.DTO.UserDTO;
import org.yassine.project_pfe.Entities.Role;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Services.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<UserDTO>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @GetMapping("/info/{email}")
    public ResponseEntity<UserDTO> getUserInfo(@PathVariable String email) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = authentication.getName();
        
        // Only allow users to get their own info
        if (!currentUserEmail.equals(email)) {
            return ResponseEntity.status(403).build();
        }
        
        User user = userService.findByEmail(email);
        if (user != null) {
            return ResponseEntity.ok(userService.toDTO(user));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<UserDTO>> getByRole(@PathVariable Role role) {
        return ResponseEntity.ok(userService.getByRole(role));
    }

    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<UserDTO> create(@RequestBody User user) {
        return ResponseEntity.ok(userService.toDTO(userService.create(user)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> updateData) {
        User existingUser = userService.findById(id);
        if (existingUser == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Verify current password if provided
        String currentPassword = (String) updateData.get("currentPassword");
        if (currentPassword != null && !currentPassword.trim().isEmpty()) {
            if (!userService.verifyPassword(existingUser, currentPassword)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Current password is incorrect"));
            }
        }
        
        // Update fields
        String firstName = (String) updateData.get("firstName");
        String lastName = (String) updateData.get("lastName");
        String phone = (String) updateData.get("phone");
        
        if (firstName != null && !firstName.trim().isEmpty()) {
            existingUser.setFirstName(firstName.trim());
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            existingUser.setLastName(lastName.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            existingUser.setPhone(phone.trim());
        }
        
        User updatedUser = userService.update(id, existingUser);
        return ResponseEntity.ok(Map.of(
            "message", "Profile updated successfully",
            "user", userService.toDTO(updatedUser)
        ));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<?> resetPassword(@PathVariable Long id, @RequestBody Map<String, Object> passwordData) {
        User existingUser = userService.findById(id);
        if (existingUser == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Verify current password
        String currentPassword = (String) passwordData.get("currentPassword");
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Current password is required"));
        }
        
        if (!userService.verifyPassword(existingUser, currentPassword)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Current password is incorrect"));
        }
        
        // Set new password
        String newPassword = (String) passwordData.get("newPassword");
        if (newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "New password must be at least 6 characters"));
        }
        
        userService.updatePassword(existingUser, newPassword);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO> getCurrentUserProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User currentUser = userService.findByEmail(email);
        if (currentUser != null) {
            return ResponseEntity.ok(userService.toDTO(currentUser));
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> updateData) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User currentUser = userService.findByEmail(email);
        
        if (currentUser == null) {
            return ResponseEntity.notFound().build();
        }

        // Verify current password
        String currentPassword = (String) updateData.get("currentPassword");
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Current password is required"
            ));
        }

        // Verify password matches (you might want to use a password encoder here)
        if (!userService.verifyPassword(currentUser, currentPassword)) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Current password is incorrect"
            ));
        }

        // Update user information
        String firstName = (String) updateData.get("firstName");
        String lastName = (String) updateData.get("lastName");
        String phone = (String) updateData.get("phone");

        if (firstName != null && !firstName.trim().isEmpty()) {
            currentUser.setFirstName(firstName.trim());
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            currentUser.setLastName(lastName.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            currentUser.setPhone(phone.trim());
        }

        User updatedUser = userService.update(currentUser.getId(), currentUser);
        
        return ResponseEntity.ok(Map.of(
            "message", "Profile updated successfully",
            "user", userService.toDTO(updatedUser)
        ));
    }
}