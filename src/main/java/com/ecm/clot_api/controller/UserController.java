package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.LoginRequest;
import com.ecm.clot_api.dto.UserRequest;
import jakarta.validation.Valid;
import com.ecm.clot_api.service.UserService;
import lombok.RequiredArgsConstructor;
import com.ecm.clot_api.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final com.ecm.clot_api.service.RegistrationVerificationService verificationService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody UserRequest userRequest) {
        AuthResponse response = userService.register(userRequest);
        verificationService.sendOtp(userRequest.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(ApiResponse.success(userService.login(loginRequest)));
    }
}
