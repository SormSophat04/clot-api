package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.size.SizeRequest;
import com.ecm.clot_api.dto.size.SizeResponse;
import com.ecm.clot_api.service.SizeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SizeController.class)
@AutoConfigureMockMvc(addFilters = false)
class SizeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SizeService sizeService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    void createSizeShouldReturnCreated() throws Exception {
        SizeRequest request = new SizeRequest("M");
        SizeResponse response = new SizeResponse(1L, "M", null, null);

        when(sizeService.createSize(any(SizeRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/sizes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sizeId").value(1))
                .andExpect(jsonPath("$.sizeName").value("M"));
    }

    @Test
    void createSizeShouldReturnBadRequestWhenNameBlank() throws Exception {
        SizeRequest request = new SizeRequest("");

        mockMvc.perform(post("/api/sizes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getSizeByIdShouldReturnOk() throws Exception {
        SizeResponse response = new SizeResponse(1L, "M", null, null);
        when(sizeService.getSizeById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/sizes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sizeId").value(1))
                .andExpect(jsonPath("$.sizeName").value("M"));
    }

    @Test
    void getSizeByIdShouldReturnNotFound() throws Exception {
        when(sizeService.getSizeById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Size not found"));

        mockMvc.perform(get("/api/sizes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllSizesShouldReturnOk() throws Exception {
        SizeResponse first = new SizeResponse(1L, "S", null, null);
        SizeResponse second = new SizeResponse(2L, "M", null, null);
        when(sizeService.getAllSizes()).thenReturn(List.of(first, second));

        mockMvc.perform(get("/api/sizes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sizeId").value(1))
                .andExpect(jsonPath("$[1].sizeId").value(2));
    }

    @Test
    void updateSizeShouldReturnOk() throws Exception {
        SizeRequest request = new SizeRequest("UpdatedL");
        SizeResponse response = new SizeResponse(1L, "UpdatedL", null, null);
        when(sizeService.updateSize(1L, request)).thenReturn(response);

        mockMvc.perform(put("/api/sizes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sizeName").value("UpdatedL"));
    }

    @Test
    void deleteSizeShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/sizes/1"))
                .andExpect(status().isNoContent());
    }
}