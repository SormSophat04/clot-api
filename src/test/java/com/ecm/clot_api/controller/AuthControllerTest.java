package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.ForgotPasswordRequest;
import com.ecm.clot_api.dto.ResetPasswordRequest;
import com.ecm.clot_api.dto.VerifyOtpRequest;
import com.ecm.clot_api.dto.UserResponse;
import com.ecm.clot_api.service.PasswordResetService;
import com.ecm.clot_api.service.UserService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private PasswordResetService passwordResetService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    //    @Test
//    void getCurrentUserShouldReturnOk() throws Exception {
//        UserResponse response = new UserResponse(1L, "testuser", "1234567890", "test@example.com", Set.of("USER"));
//        when(userService.getCurrentUser(any())).thenReturn(response);
//
//        mockMvc.perform(get("/api/auth/me")
//                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("1234567890")))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true));
//    }

    @Test
    void logoutShouldReturnOk() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("Successfully logged out"));
    }

    @Test
    void forgotPasswordShouldReturnOk() throws Exception {
        ForgotPasswordRequest request = new ForgotPasswordRequest("test@example.com");
        
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void verifyOtpShouldReturnOk() throws Exception {
        VerifyOtpRequest request = new VerifyOtpRequest("test@example.com", "123456");

        mockMvc.perform(post("/api/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void resetPasswordShouldReturnOk() throws Exception {
        ResetPasswordRequest request = new ResetPasswordRequest("test@example.com", "123456", "newPassword123");

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}