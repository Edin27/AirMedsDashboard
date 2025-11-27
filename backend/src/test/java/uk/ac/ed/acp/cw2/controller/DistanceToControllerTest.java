package uk.ac.ed.acp.cw2.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.acp.cw2.dto.LngLatPairRequest;
import uk.ac.ed.acp.cw2.service.GeometricService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServiceController.class)
public class DistanceToControllerTest {
    @MockitoBean
    GeometricService geometricService;

    @Autowired
    private MockMvc mockMvc;


    @Test
    @DisplayName("POST /distanceTo with valid input returns 200 and distance")
    public void testDistanceTo_ValidInput() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceRequest = """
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
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("0.003616"));
    }

    @Test
    @DisplayName("POST /distanceTo with null input returns 400")
    public void testDistanceTo_NullInput() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceRequest = """
                {
                    "position1": {
                        "lng": null,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /distanceTo with missing field returns 400")
    public void testDistanceTo_MissingInput() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -3.192473
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /distanceTo with NaN input returns 400")
    public void testDistanceTo_NaNInput() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": "NaN",
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /distanceTo with longitude out of range returns 400")
    public void testDistanceTo_LngOutOfRange() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -181,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /distanceTo with latitude out of range returns 400")
    public void testDistanceTo_LatOutOfRange() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 91
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /distanceTo with malformed JSON input returns 400")
    public void testDistanceTo_MalformedInput() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceRequest = """
                {
                    "position1": {
                        "lng": -3.192473
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceRequest))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /distanceTo with wrong field name returns 400")
    public void testDistanceTo_WrongFieldName() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceToRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "longitude": -3.192473,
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
    @DisplayName("POST /distanceTo ignores extra data returns 200 and correct response")
    public void testDistanceTo_ExtraData() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceToRequest = """
                {
                     "position1": {
                         "lng": -3.192473,
                         "lat": 55.946233
                     },
                     "position2": {
                         "lng": -3.192473,
                         "lat": 55.942617
                     },
                     "position3": {
                         "lng": -3.000000,
                         "lat": 55.000000
                     }
                 }
            """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceToRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("0.003616"));
    }

    @Test
    @DisplayName("POST /distanceTo input with duplicated key process last key-value, returns 200 and correct response")
    public void testDistanceTo_DuplicatedKey() throws Exception {
        when(geometricService.distanceTo(any(LngLatPairRequest.class))).thenReturn(0.003616);

        String distanceToRequest = """
                {
                     "position1": {
                         "lng": -3.192473,
                         "lat": 55.946233,
                         "lat": 55.000000
                     },
                     "position2": {
                         "lng": -3.192473,
                         "lat": 55.942617
                     },
                     "position2": {
                         "lng": -3.000000,
                         "lat": 55.000000
                     }
                 }
            """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distanceToRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("0.003616"));
    }

}
