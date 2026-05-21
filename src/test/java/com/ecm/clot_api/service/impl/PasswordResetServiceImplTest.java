package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.ForgotPasswordRequest;
import com.ecm.clot_api.dto.ResetPasswordRequest;
import com.ecm.clot_api.dto.VerifyOtpRequest;
import com.ecm.clot_api.repository.PasswordResetTokenRepository;
import com.ecm.clot_api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceImplTest {

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordResetServiceImpl passwordResetService;

    @Test
    void sendOtpShouldThrowNotFoundWhenUserNotExists() {
        ForgotPasswordRequest request = new ForgotPasswordRequest("test@example.com");
        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByPhone("test@example.com")).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.sendOtp(request)
        );
    }

    @Test
    void verifyOtpShouldThrowBadRequestWhenNoToken() {
        VerifyOtpRequest request = new VerifyOtpRequest("test@example.com", "123456");
        when(tokenRepository.findTopByIdentifierOrderByExpiresAtDesc("test@example.com")).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.verifyOtp(request)
        );
    }

    @Test
    void resetPasswordShouldThrowBadRequestWhenNoToken() {
        ResetPasswordRequest request = new ResetPasswordRequest("test@example.com", "123456", "newPassword");
        when(tokenRepository.findTopByIdentifierOrderByExpiresAtDesc("test@example.com")).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.resetPassword(request)
        );
    }
}
