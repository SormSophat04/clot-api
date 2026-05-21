package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.color.ColorRequest;
import com.ecm.clot_api.dto.color.ColorResponse;
import com.ecm.clot_api.service.ColorService;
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

@WebMvcTest(controllers = ColorController.class)
@AutoConfigureMockMvc(addFilters = false)
class ColorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ColorService colorService;

    @MockBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    void createColorShouldReturnCreated() throws Exception {
        ColorRequest request = new ColorRequest("Red");
        ColorResponse response = new ColorResponse(1L, "Red", null, null);

        when(colorService.createColor(any(ColorRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/colors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.colorId").value(1))
                .andExpect(jsonPath("$.colorName").value("Red"));
    }

    @Test
    void createColorShouldReturnBadRequestWhenNameBlank() throws Exception {
        ColorRequest request = new ColorRequest("");

        mockMvc.perform(post("/api/colors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getColorByIdShouldReturnOk() throws Exception {
        ColorResponse response = new ColorResponse(1L, "Red", null, null);
        when(colorService.getColorById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/colors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.colorId").value(1))
                .andExpect(jsonPath("$.colorName").value("Red"));
    }

    @Test
    void getColorByIdShouldReturnNotFound() throws Exception {
        when(colorService.getColorById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Color not found"));

        mockMvc.perform(get("/api/colors/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllColorsShouldReturnOk() throws Exception {
        ColorResponse first = new ColorResponse(1L, "Red", null, null);
        ColorResponse second = new ColorResponse(2L, "Blue", null, null);
        when(colorService.getAllColors()).thenReturn(List.of(first, second));

        mockMvc.perform(get("/api/colors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].colorId").value(1))
                .andExpect(jsonPath("$[1].colorId").value(2));
    }

    @Test
    void updateColorShouldReturnOk() throws Exception {
        ColorRequest request = new ColorRequest("UpdatedRed");
        ColorResponse response = new ColorResponse(1L, "UpdatedRed", null, null);
        when(colorService.updateColor(1L, request)).thenReturn(response);

        mockMvc.perform(put("/api/colors/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.colorName").value("UpdatedRed"));
    }

    @Test
    void deleteColorShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/colors/1"))
                .andExpect(status().isNoContent());
    }
}