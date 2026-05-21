package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.AuthResponse;
import com.ecm.clot_api.dto.VerifyOtpRequest;
import com.ecm.clot_api.dto.UserResponse;
import com.ecm.clot_api.service.RegistrationVerificationService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RegistrationVerificationController.class)
@AutoConfigureMockMvc(addFilters = false)
class RegistrationVerificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RegistrationVerificationService verificationService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    void verifyRegistrationShouldReturnOk() throws Exception {
        VerifyOtpRequest request = new VerifyOtpRequest("test@example.com", "123456");
        AuthResponse response = new AuthResponse("jwtToken", new UserResponse(1L, "testuser", "1234567890", "test@example.com", Set.of("USER")));

        when(verificationService.verifyOtp(any(VerifyOtpRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("jwtToken"));
    }

    @Test
    void resendOtpShouldReturnOk() throws Exception {
        mockMvc.perform(post("/api/auth/register/resend-otp")
                        .param("email", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}