package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.DTO.UserDTO;
import org.yassine.project_pfe.Entities.Role;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Services.UserService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        log.info("Auth test endpoint accessed");
        Map<String, String> response = new HashMap<>();
        response.put("message", "Auth endpoint is working");
        response.put("status", "OK");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");
        
        log.info("Login attempt for email: {}", email);

        try {
            // Find user by email (you'll need to add this method to UserService)
            User user = userService.findByEmail(email);
            
            if (user != null && passwordEncoder.matches(password, user.getPassword())) {
                // Create simple token (in production, use JWT)
                String token = "token-" + System.currentTimeMillis();
                
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("role", user.getRole().toString());
                response.put("userId", user.getId());
                response.put("email", user.getEmail());
                
                log.info("Login successful for email: {}", email);
                return ResponseEntity.ok(response);
            } else {
                log.warn("Login failed for email: {}", email);
                return ResponseEntity.badRequest().build();
            }
        } catch (Exception e) {
            log.error("Login error for email: {}", email, e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody User signupRequest) {
        log.info("Signup attempt for email: {}", signupRequest.getEmail());
        
        try {
            // Check if user already exists
            if (userService.findByEmail(signupRequest.getEmail()) != null) {
                log.warn("User already exists with email: {}", signupRequest.getEmail());
                return ResponseEntity.badRequest().build();
            }

            // Encode password
            signupRequest.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
            
            // Set default role if not provided
            if (signupRequest.getRole() == null) {
                signupRequest.setRole(Role.TENANT);
            }

            // Create user
            User createdUser = userService.create(signupRequest);
            
            // Create simple token
            String token = "token-" + System.currentTimeMillis();
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("role", createdUser.getRole().toString());
            response.put("userId", createdUser.getId());
            response.put("email", createdUser.getEmail());
            
            log.info("Signup successful for email: {}", createdUser.getEmail());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Signup error for email: {}", signupRequest.getEmail(), e);
            return ResponseEntity.badRequest().build();
        }
    }
}
