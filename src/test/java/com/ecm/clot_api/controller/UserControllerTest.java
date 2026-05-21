package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.LoginRequest;
import com.ecm.clot_api.dto.UserRequest;
import com.ecm.clot_api.service.RegistrationVerificationService;
import com.ecm.clot_api.service.UserService;
import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private RegistrationVerificationService verificationService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    void registerShouldReturnCreated() throws Exception {
        UserRequest request = new UserRequest("testuser", "1234567890", "test@example.com", "password123");
        AuthResponse authResponse = new AuthResponse(null, new UserResponse(1L, "testuser", "1234567890", "test@example.com", Set.of("USER")));

        when(userService.register(any(UserRequest.class))).thenReturn(authResponse);
        doNothing().when(verificationService).sendOtp(any(String.class));

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.user.userId").value(1));
    }

    @Test
    void registerShouldReturnBadRequestWhenUsernameBlank() throws Exception {
        UserRequest request = new UserRequest("", "1234567890", "test@example.com", "password123");

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void loginShouldReturnOk() throws Exception {
        LoginRequest request = new LoginRequest("1234567890", "password123", false);
        AuthResponse authResponse = new AuthResponse("jwtToken", new UserResponse(1L, "testuser", "1234567890", "test@example.com", Set.of("USER")));

        when(userService.login(any(LoginRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("jwtToken"));
    }

    @Test
    void loginShouldReturnBadRequestWhenPhoneBlank() throws Exception {
        LoginRequest request = new LoginRequest("", "password123", false);

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}