package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.VerifyOtpRequest;

public interface RegistrationVerificationService {
    void sendOtp(String email);
    AuthResponse verifyOtp(VerifyOtpRequest request);
    void resendOtp(String email);
}
