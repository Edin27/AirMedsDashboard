package uk.ac.ed.acp.cw2.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DistanceToIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final double TOLERANCE = 1e-12;

    @Test
    @DisplayName("/POST distanceTo end-to-end valid input returns 200 and correct distance")
    void testDistanceToEnd2End_ValidInput() throws Exception {
        String distanceToRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        MvcResult result = mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceToRequest))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isNumber())
                        .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        double actualDistance = Double.parseDouble(responseBody);

        assertEquals(0.003616, actualDistance, TOLERANCE);
    }

    @Test
    @DisplayName("/POST distanceTo end-to-end same position returns 200 and zero distance")
    void testDistanceToEnd2End_SamePosition() throws Exception {
        String distanceToRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    }
                }
                """;
        MvcResult result = mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceToRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNumber())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        double actualDistance = Double.parseDouble(responseBody);

        assertEquals(0.0, actualDistance, TOLERANCE);
    }

    @Test
    @DisplayName("/POST distanceTo end-to-end invalid input returns 400")
    void testDistanceToEnd2End_InvalidInput() throws Exception {
        String distanceToRequest = """
                {
                    "position1": null,
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceToRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("/POST distanceTo end-to-end duplicated key process last key-value, returns correct response")
    void testDistanceToEnd2End_DuplicatedKey() throws Exception {
        String distanceToRequest = """
                {
                    "position1": {
                        "lng": 80.0,
                        "lat": 80.0
                    },
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        MvcResult result = mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceToRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNumber())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        double actualDistance = Double.parseDouble(responseBody);

        assertEquals(0.003616, actualDistance, TOLERANCE);
    }

}
