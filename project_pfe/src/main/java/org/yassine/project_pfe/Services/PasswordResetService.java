package org.yassine.project_pfe.Services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.yassine.project_pfe.Entities.User;
import org.yassine.project_pfe.Repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private final EmailService emailService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // In-memory storage for reset codes: email -> ResetCodeData
    private final Map<String, ResetCodeData> resetCodes = new ConcurrentHashMap<>();

    private static final int CODE_EXPIRY_MINUTES = 15;

    public record ResetCodeData(String code, LocalDateTime expiresAt, boolean verified) {
        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expiresAt);
        }
    }

    public record ResetResult(boolean success, String code, String message) {}

    public ResetResult requestPasswordReset(String email) {
        System.out.println("[DEBUG] requestPasswordReset called with email: " + email);
        log.info("Looking up email: '{}'", email);
        
        // Direct database lookup
        System.out.println("[DEBUG] Searching database for users...");
        User user = userRepository.findAll().stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst()
                .orElse(null);
        
        System.out.println("[DEBUG] User found: " + (user != null ? user.getEmail() : "null"));
        
        if (user == null) {
            log.warn("Email not found in database: '{}'", email);
            return new ResetResult(false, null, "Email not found");
        }
        
        // Generate 6-digit code
        String code = generateSixDigitCode();
        System.out.println("[DEBUG] Generated code: " + code);
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES);

        // Store code with normalized email
        resetCodes.put(email.toLowerCase().trim(), new ResetCodeData(code, expiresAt, false));

        // Print code to console for development
        System.out.println("\n============================================");
        System.out.println("RESET CODE for " + email + ": " + code);
        System.out.println("============================================\n");
        log.info("RESET CODE for {}: {}", email, code);

        // Send email
        try {
            emailService.sendPasswordResetCodeEmail(user.getEmail(), code);
            log.info("Password reset email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send email, but code is available in console", e);
        }

        return new ResetResult(true, code, "Code generated successfully");
    }

    public boolean verifyResetCode(String email, String code) {
        String normalizedEmail = email.toLowerCase().trim();
        ResetCodeData data = resetCodes.get(normalizedEmail);
        
        if (data == null) {
            log.warn("No reset code found for email: {}", email);
            return false;
        }

        if (data.isExpired()) {
            log.warn("Reset code expired for email: {}", email);
            resetCodes.remove(normalizedEmail);
            return false;
        }

        if (!data.code().equals(code)) {
            log.warn("Invalid reset code for email: {}", email);
            return false;
        }

        // Mark as verified
        resetCodes.put(normalizedEmail, new ResetCodeData(data.code(), data.expiresAt(), true));
        log.info("Reset code verified for email: {}", email);
        return true;
    }

    public boolean resetPassword(String email, String newPassword) {
        String normalizedEmail = email.toLowerCase().trim();
        ResetCodeData data = resetCodes.get(normalizedEmail);
        
        if (data == null || !data.verified()) {
            log.warn("Password reset attempted without verification for email: {}", email);
            return false;
        }

        if (data.isExpired()) {
            log.warn("Reset session expired for email: {}", email);
            resetCodes.remove(normalizedEmail);
            return false;
        }

        // Find user and update password directly
        User user = userRepository.findAll().stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst()
                .orElse(null);
        
        if (user == null) {
            log.warn("User not found when resetting password: {}", email);
            return false;
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // Clear the reset code
        resetCodes.remove(normalizedEmail);
        log.info("Password reset successful for email: {}", email);
        
        return true;
    }

    private String generateSixDigitCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); // 100000 to 999999
        return String.valueOf(code);
    }
}
