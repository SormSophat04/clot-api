package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.phone.SendOtpRequest;
import com.ecm.clot_api.dto.phone.VerifyPhoneRequest;
import com.ecm.clot_api.response.ApiResponse;
import com.ecm.clot_api.service.PhoneVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/phone")
public class PhoneVerificationController {

    private final PhoneVerificationService phoneVerificationService;

    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<String>> sendOtp(
            @Valid @RequestBody SendOtpRequest request) {
        phoneVerificationService.sendVerificationCode(request.phoneNumber());
        return ResponseEntity.ok(ApiResponse.success("Verification code sent successfully."));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyPhone(
            @Valid @RequestBody VerifyPhoneRequest request) {
        AuthResponse response = phoneVerificationService.verifyPhone(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}