package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.LoginRequest;
import com.ecm.clot_api.dto.UserRequest;
import com.ecm.clot_api.dto.UserResponse;
import com.ecm.clot_api.security.AuthUser;

import java.util.Optional;

public interface UserService {
    Optional<AuthUser> findUserByPhoneNumber(String phoneNumber);
    AuthResponse register(UserRequest userRequest);
    AuthResponse login(LoginRequest loginRequest);
    UserResponse getCurrentUser(String username);
}
