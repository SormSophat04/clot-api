package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.VerifyOtpRequest;
import com.ecm.clot_api.response.ApiResponse;
import com.ecm.clot_api.service.RegistrationVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/register")
public class RegistrationVerificationController {

    private final RegistrationVerificationService verificationService;

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyRegistration(
            @Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(ApiResponse.success(verificationService.verifyOtp(request)));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<String>> resendOtp(@RequestParam String email) {
        verificationService.resendOtp(email);
        return ResponseEntity.ok(ApiResponse.success("Verification code resent successfully."));
    }
}
