package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.phone.VerifyPhoneRequest;

public interface PhoneVerificationService {
    void sendVerificationCode(String phoneNumber);
    AuthResponse verifyPhone(VerifyPhoneRequest request);
}