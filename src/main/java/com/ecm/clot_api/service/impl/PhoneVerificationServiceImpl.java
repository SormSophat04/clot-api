package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.config.FirebaseConfig;
import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.phone.VerifyPhoneRequest;
import com.ecm.clot_api.entity.User;
import com.ecm.clot_api.entity.VerificationToken;
import com.ecm.clot_api.jwt.JwtService;
import com.ecm.clot_api.repository.UserRepository;
import com.ecm.clot_api.repository.VerificationTokenRepository;
import com.ecm.clot_api.security.AuthUser;
import com.ecm.clot_api.service.PhoneVerificationService;
import com.ecm.clot_api.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhoneVerificationServiceImpl implements PhoneVerificationService {

    private static final int OTP_EXPIRY_MINUTES = 10;
    private final SecureRandom secureRandom = new SecureRandom();

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final FirebaseConfig firebaseConfig;
    private final JwtService jwtService;
    private final UserService userService;

    @Override
    public void sendVerificationCode(String phoneNumber) {
        User user = userRepository.findByPhone(phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No account found with that phone number"));

        if (user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account is already verified");
        }

        tokenRepository.deleteAllByPhone(phoneNumber);

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));

        VerificationToken token = new VerificationToken();
        token.setPhone(phoneNumber);
        token.setCode(otp);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        token.setUsed(false);
        tokenRepository.save(token);

        log.info("Phone verification OTP generated for: {}", phoneNumber);
        log.warn("SMS sending not implemented - Firebase OTP should be sent from frontend via Firebase SDK");
    }

    @Override
    public AuthResponse verifyPhone(VerifyPhoneRequest request) {
        String phoneNumber = request.phoneNumber();
        String code = request.code();

        VerificationToken token = tokenRepository
                .findTopByPhoneOrderByExpiresAtDesc(phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "No verification code was requested for this phone number"));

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

        User user = userRepository.findByPhone(phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        user.setEnabled(true);
        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);
        tokenRepository.deleteAllByPhone(phoneNumber);

        AuthUser authUser = toAuthUser(user);
        String jwtToken = jwtService.generateToken(authUser.getUsername(), authUser.getAuthorities());
        var userResponse = userService.getCurrentUser(authUser.getUsername());

        log.info("Phone verification completed for: {}", phoneNumber);
        return new AuthResponse(jwtToken, userResponse);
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

    private java.util.Set<org.springframework.security.core.authority.SimpleGrantedAuthority> grantedAuthorities(
            java.util.Set<com.ecm.clot_api.entity.Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return com.ecm.clot_api.enums.Role.USER.grantedAuthorities();
        }
        return roles.stream()
                .filter(role -> role.getName() != null && !role.getName().isBlank())
                .map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority(
                        "ROLE_" + role.getName().toUpperCase()))
                .collect(java.util.stream.Collectors.toSet());
    }
}
