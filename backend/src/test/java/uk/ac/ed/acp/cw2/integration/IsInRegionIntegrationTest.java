package uk.ac.ed.acp.cw2.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class IsInRegionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("/POST isInRegion end-to-end with valid input returns 200 and correct response")
    void testInRegionEnd2End_ValidInput() throws Exception{
    String isInRegionRequest = """
            {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "region": {
                        "name": "central",
                        "vertices": [
                            {
                                "lng": -3.192473,
                                "lat": 55.946233
                            },
                            {
                                "lng": -3.192473,
                                "lat": 55.942617
                            },
                            {
                                "lng": -3.184319,
                                "lat": 55.942617
                            },
                            {
                                "lng": -3.184319,
                                "lat": 55.946233
                            },
                            {
                                "lng": -3.192473,
                                "lat": 55.946233
                            }
                        ]
                    }
                }
            """;

    mockMvc.perform(post("/api/v1/isInRegion")
            .contentType(MediaType.APPLICATION_JSON)
            .content(isInRegionRequest))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isBoolean())
            .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("/POST isInRegion end-to-end duplicated key process last key-value, returns correct response")
    void testInRegionEnd2End_DuplicatedKey() throws Exception{
        String isInRegionRequest = """
            {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "position": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    },
                    "region": {
                        "name": "central",
                        "vertices": [
                            {
                                "lng": -3.192473,
                                "lat": 55.946233
                            },
                            {
                                "lng": -3.192473,
                                "lat": 55.942617
                            },
                            {
                                "lng": -3.184319,
                                "lat": 55.942617
                            },
                            {
                                "lng": -3.184319,
                                "lat": 55.946233
                            },
                            {
                                "lng": -3.192473,
                                "lat": 55.946233
                            }
                        ]
                    }
                }
            """;

        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isInRegionRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isBoolean())
                .andExpect(content().string("true"));
    }

    @Test
    @DisplayName("/POST isInRegion end-to-end with invalid input returns 400")
    void testInRegionEnd2End_InvalidInput() throws Exception{
        String isInRegionRequest = """
            {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "region": {
                        "name": "central",
                        "vertices": [
                            {
                                "lng": -3.192473,
                                "lat": 55.946233
                            },
                            {
                                "lng": -3.192473,
                                "lat": 55.942617
                            },
                            {
                                "lng": -3.184319,
                                "lat": 55.942617
                            }
                        ]
                    }
                }
            """;

        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isInRegionRequest))
                .andExpect(status().isBadRequest());
    }


}
