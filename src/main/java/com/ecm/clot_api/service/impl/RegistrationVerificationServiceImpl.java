package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.UserResponse;
import com.ecm.clot_api.dto.VerifyOtpRequest;
import com.ecm.clot_api.entity.User;
import com.ecm.clot_api.entity.VerificationToken;
import com.ecm.clot_api.jwt.JwtService;
import com.ecm.clot_api.repository.UserRepository;
import com.ecm.clot_api.repository.VerificationTokenRepository;
import com.ecm.clot_api.security.AuthUser;
import com.ecm.clot_api.service.RegistrationVerificationService;
import com.ecm.clot_api.service.UserService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationVerificationServiceImpl implements RegistrationVerificationService {

    private static final int OTP_EXPIRY_MINUTES = 10;
    private final SecureRandom secureRandom = new SecureRandom();

    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final JwtService jwtService;
    private final UserService userService;

    @Override
    public void sendOtp(String email) {
        // Find user by email
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No account found with that email"));

        if (user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account is already verified");
        }

        // Delete any previous tokens for this email
        tokenRepository.deleteAllByEmail(email);

        // Generate a 6-digit OTP
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));

        VerificationToken token = new VerificationToken();
        token.setEmail(email);
        token.setCode(otp);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        token.setUsed(false);
        tokenRepository.save(token);

        // Send OTP via HTML email
        sendVerificationEmail(email, otp);

        log.info("Registration OTP sent to email: {}", email);
    }

    @Override
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        String email = request.identifier().trim();
        String code = request.code().trim();

        VerificationToken token = tokenRepository
                .findTopByEmailOrderByExpiresAtDesc(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "No verification code was requested for this email"));

        if (token.isUsed()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This code has already been used");
        }
        if (token.isExpired()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Verification code has expired. Please request a new one");
        }
        if (!token.getCode().equals(code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid verification code");
        }

        // Activate the user
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        user.setEnabled(true);
        userRepository.save(user);

        // Mark token as used
        token.setUsed(true);
        tokenRepository.save(token);
        tokenRepository.deleteAllByEmail(email);

        // Generate JWT token and return AuthResponse
        AuthUser authUser = toAuthUser(user);
        String jwtToken = jwtService.generateToken(authUser.getUsername(), authUser.getAuthorities());
        UserResponse userResponse = userService.getCurrentUser(authUser.getUsername());
        
        log.info("Registration verified successfully for email: {}", email);
        return new AuthResponse(jwtToken, userResponse);
    }

    @Override
    public void resendOtp(String email) {
        sendOtp(email);
    }

    private void sendVerificationEmail(String toEmail, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Verify Your CLOT Registration");

            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <body style="font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 40px;">
                    <div style="background-color: #ffffff; max-width: 600px; margin: 0 auto; padding: 40px; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.05);">
                        <div style="text-align: center; margin-bottom: 30px;">
                            <h1 style="color: #000; font-size: 28px; font-weight: 800; margin: 0;">CLOT</h1>
                        </div>
                        <h2 style="color: #111; font-size: 20px; font-weight: 600; text-align: center; margin-bottom: 24px;">Welcome to CLOT!</h2>
                        <p style="color: #666; font-size: 16px; line-height: 24px; text-align: center; margin-bottom: 32px;">
                            Use the code below to verify your email and complete your registration. This code is valid for 10 minutes.
                        </p>
                        <div style="background-color: #f8f8f8; border-radius: 12px; padding: 24px; text-align: center; margin-bottom: 32px;">
                            <span style="font-size: 36px; font-weight: 700; letter-spacing: 12px; color: #8E6CEF; font-family: monospace;">%s</span>
                        </div>
                        <p style="color: #999; font-size: 14px; line-height: 20px; text-align: center;">
                            If you didn't attempt to register on CLOT, you can safely ignore this email.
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
            log.error("Failed to send HTML verification email to {}: {}", toEmail, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to send verification email. Please try again.");
        }
    }

    private AuthUser toAuthUser(User user) {
        return AuthUser.builder()
                .username(user.getPhone())
                .password(user.getPassword())
                .authorities(grantedAuthorities(user.getRoles()))
                .accountNonExpired(user.isAccountNonExpired())
                .accountNonLocked(user.isAccountNonLocked())
                .credentialsNonExpired(user.isCredentialsNonExpired())
                .enabled(user.isEnabled())
                .build();
    }

    private Set<SimpleGrantedAuthority> grantedAuthorities(Set<com.ecm.clot_api.entity.Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return com.ecm.clot_api.enums.Role.USER.grantedAuthorities();
        }

        return roles.stream()
                .filter(role -> role.getName() != null && !role.getName().isBlank())
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()))
                .collect(Collectors.toSet());
    }
}
