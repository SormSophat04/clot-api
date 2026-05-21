package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.ForgotPasswordRequest;
import com.ecm.clot_api.dto.ResetPasswordRequest;
import com.ecm.clot_api.dto.VerifyOtpRequest;
import com.ecm.clot_api.entity.PasswordResetToken;
import com.ecm.clot_api.entity.User;
import com.ecm.clot_api.repository.PasswordResetTokenRepository;
import com.ecm.clot_api.repository.UserRepository;
import com.ecm.clot_api.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.mail.internet.MimeMessage;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final int OTP_EXPIRY_MINUTES = 10;
    private final SecureRandom secureRandom = new SecureRandom();

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Override
    public void sendOtp(ForgotPasswordRequest request) {
        String identifier = request.identifier().trim();

        // Find user by email (case-insensitive) or phone
        User user = userRepository.findByEmailIgnoreCase(identifier)
                .or(() -> userRepository.findByPhone(identifier))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No account found with that email or phone number"));

        // Delete any previous tokens for this identifier
        tokenRepository.deleteAllByIdentifier(identifier);

        // Generate a 6-digit OTP
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));

        PasswordResetToken token = new PasswordResetToken();
        token.setIdentifier(identifier);
        token.setCode(otp);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        token.setUsed(false);
        tokenRepository.save(token);

        // Send OTP via HTML email
        sendOtpEmail(user.getEmail(), otp);

        log.info("OTP sent to identifier: {}", identifier);
    }

    @Override
    public void verifyOtp(VerifyOtpRequest request) {
        findValidToken(request.identifier(), request.code());
        log.info("OTP verified for identifier: {}", request.identifier());
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken token = findValidToken(request.identifier(), request.code());

        User user = userRepository.findByEmailIgnoreCase(request.identifier())
                .or(() -> userRepository.findByPhone(request.identifier()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);
        tokenRepository.deleteAllByIdentifier(request.identifier());

        log.info("Password reset successfully for identifier: {}", request.identifier());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private PasswordResetToken findValidToken(String identifier, String code) {
        PasswordResetToken token = tokenRepository
                .findTopByIdentifierOrderByExpiresAtDesc(identifier.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "No OTP was requested for this account"));

        if (token.isUsed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This OTP has already been used");
        }
        if (token.isExpired()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "OTP has expired. Please request a new one");
        }
        if (!token.getCode().equals(code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OTP code");
        }
        return token;
    }

    private void sendOtpEmail(String toEmail, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Reset Your CLOT Password");

            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <body style="font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 40px;">
                    <div style="background-color: #ffffff; max-width: 600px; margin: 0 auto; padding: 40px; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.05);">
                        <div style="text-align: center; margin-bottom: 30px;">
                            <h1 style="color: #000; font-size: 28px; font-weight: 800; margin: 0;">CLOT</h1>
                        </div>
                        <h2 style="color: #111; font-size: 20px; font-weight: 600; text-align: center; margin-bottom: 24px;">Verification Code</h2>
                        <p style="color: #666; font-size: 16px; line-height: 24px; text-align: center; margin-bottom: 32px;">
                            Use the code below to reset your password. This code is valid for 10 minutes.
                        </p>
                        <div style="background-color: #f8f8f8; border-radius: 12px; padding: 24px; text-align: center; margin-bottom: 32px;">
                            <span style="font-size: 36px; font-weight: 700; letter-spacing: 12px; color: #E94560; font-family: monospace;">%s</span>
                        </div>
                        <p style="color: #999; font-size: 14px; line-height: 20px; text-align: center;">
                            If you didn't request a password reset, you can safely ignore this email.
                        </p>
                        <div style="border-top: 1px solid #eee; margin-top: 40px; padding-top: 20px; text-align: center;">
                            <p style="color: #bbb; font-size: 12px; margin: 0;">&copy; 2026 CLOT E-Commerce Store</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(otp);

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send HTML OTP email to {}: {}", toEmail, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to send verification email. Please try again.");
        }
    }
}