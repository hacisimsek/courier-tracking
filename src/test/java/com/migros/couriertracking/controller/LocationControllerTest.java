package com.migros.couriertracking.controller;

import com.migros.couriertracking.service.LocationIngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LocationController.class)
class LocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LocationIngestionService ingestionService;

    @Test
    void validPingIsAccepted() throws Exception {
        String body = """
                {"courierId":"c1","time":"2024-01-01T10:00:00Z","lat":40.99,"lng":29.12}
                """;
        mockMvc.perform(post("/api/v1/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted());

        verify(ingestionService).ingest(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void missingCourierIdIsRejected() throws Exception {
        String body = """
                {"time":"2024-01-01T10:00:00Z","lat":40.99,"lng":29.12}
                """;
        mockMvc.perform(post("/api/v1/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void outOfRangeLatitudeIsRejected() throws Exception {
        String body = """
                {"courierId":"c1","time":"2024-01-01T10:00:00Z","lat":999.0,"lng":29.12}
                """;
        mockMvc.perform(post("/api/v1/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
