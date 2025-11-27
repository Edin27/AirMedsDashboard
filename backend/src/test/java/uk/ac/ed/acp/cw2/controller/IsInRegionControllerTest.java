package uk.ac.ed.acp.cw2.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.acp.cw2.configuration.IlpRestServiceConfig;
import uk.ac.ed.acp.cw2.dto.IsInRegionRequest;
import uk.ac.ed.acp.cw2.service.GeometricService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServiceController.class)
@Import(IlpRestServiceConfig.class)
public class IsInRegionControllerTest {

    @MockitoBean
    GeometricService geometricService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /isInRegion with valid input returns 200 and correct response")
    public void testIsInRegion_ValidInput() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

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
                .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("POST /isInRegion with regions unnamed returns 400")
    public void testIsInRegion_Unnamed() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "region": {
                        "name": " ",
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
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isInRegion with null input returns 400")
    public void testIsInRegion_NullInput() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                {
                    "position": null,
                    "region": {
                        "name": null,
                        "vertices": [
                            {
                                "lng": null,
                                "lat": 55.946233
                            },
                            null,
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
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /isInRegion with missing field returns 400")
    public void testIsInRegion_MissingInput() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "region": {
                        "name": "central"
                    }
                }
            """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isInRegionRequest))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /isInRegion with NaN input returns 400")
    public void testIsInRegion_NaNInput() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                 {
                    "position": {
                        "lng": "NaN",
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
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isInRegion with longitude out of range returns 400")
    public void testIsInRegion_LngOutOfRange() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                {
                    "position": {
                        "lng": 200,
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
                                "lng": -180.000000000001,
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
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isInRegion with latitude out of range returns 400")
    public void testIsInRegion_LatOutOfRange() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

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
                                "lat": 90.000000000001
                            },
                            {
                                "lng": -3.184319,
                                "lat": 55.942617
                            },
                            {
                                "lng": -3.184319,
                                "lat": -90.000000000001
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
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isInRegion with region less than 4 vertices (ie: less than 3 unique + closing vertex) returns 400")
    public void testIsInRegion_InvalidAngle() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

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
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isInRegion with no closed region (ie: first and last vertices are not the same) returns 400")
    public void testIsInRegion_AngleOutOfRange() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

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
                                "lng": -4.192473,
                                "lat": 54.946233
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
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /isInRegion with malformed JSON input returns 400")
    public void testIsInRegion_MalformedInput() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                 {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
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
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /isInRegion with wrong field name returns 400")
    public void testIsInRegion_WrongFieldName() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                 {
                    "point": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "reg": {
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
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isInRegion ignores extra data returns 200 and correct response")
    public void testIsInRegion_ExtraData() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                 {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "region": {
                        "name": "central",
                        "id": 34,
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
                .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("POST /isInRegion input with duplicated key process last key-value, returns 200 and correct response")
    public void testIsInRegion_DuplicatedKey() throws Exception {
        when(geometricService.isInRegion(any(IsInRegionRequest.class))).thenReturn(false);

        String isInRegionRequest = """
                 {
                    "position": {
                        "lng": 1.234,
                        "lat": 1.222
                    },
                    "position": {
                        "lng": 80,
                        "lat": 80
                    },
                    "region": {
                        "name": "central",
                        "name": "start",
                        "vertices": [
                            {
                                "lng": -3.192473,
                                "lat": 55.946233
                            },
                            {
                                "lng": -3.192473,
                                "lat": 55.942617,
                                "lng": -3.000000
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
                .andExpect(content().string("false"));
    }


}

