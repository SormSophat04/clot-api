package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.ForgotPasswordRequest;
import com.ecm.clot_api.dto.ResetPasswordRequest;
import com.ecm.clot_api.dto.VerifyOtpRequest;

public interface PasswordResetService {
    void sendOtp(ForgotPasswordRequest request);
    void verifyOtp(VerifyOtpRequest request);
    void resetPassword(ResetPasswordRequest request);
}
