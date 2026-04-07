package org.yassine.project_pfe.Controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.yassine.project_pfe.Services.PasswordResetService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        log.info("Password reset requested for email: {}", email);

        Map<String, String> response = new HashMap<>();

        if (email == null || email.isEmpty()) {
            response.put("error", "Email is required");
            return ResponseEntity.badRequest().body(response);
        }

        var result = passwordResetService.requestPasswordReset(email);
        boolean sent = result.success();
        String code = result.code();

        if (sent) {
            response.put("message", "Reset code sent! Check your email or console.");
            response.put("code", code); // DEV: return code for testing
            return ResponseEntity.ok(response);
        } else {
            // Email not found in database
            response.put("error", "No account found with this email address.");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/verify-reset-code")
    public ResponseEntity<Map<String, String>> verifyResetCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");

        log.info("Reset code verification attempt for email: {}", email);

        Map<String, String> response = new HashMap<>();

        if (email == null || code == null) {
            response.put("error", "Email and code are required");
            return ResponseEntity.badRequest().body(response);
        }

        boolean valid = passwordResetService.verifyResetCode(email, code);

        if (valid) {
            response.put("message", "Code verified successfully");
            response.put("verified", "true");
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Invalid or expired code");
            response.put("verified", "false");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String newPassword = request.get("newPassword");

        log.info("Password reset attempt for email: {}", email);

        Map<String, String> response = new HashMap<>();

        if (email == null || newPassword == null || newPassword.length() < 6) {
            response.put("error", "Email and new password (min 6 chars) are required");
            return ResponseEntity.badRequest().body(response);
        }

        boolean success = passwordResetService.resetPassword(email, newPassword);

        if (success) {
            response.put("message", "Password reset successful");
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Failed to reset password. Please request a new code.");
            return ResponseEntity.badRequest().body(response);
        }
    }
}
