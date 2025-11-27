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
public class IsCloseToControllerTest {
    @MockitoBean
    GeometricService geometricService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /isCloseTo with valid input returns 200 and correct response")
    public void testIsCloseTo_ValidInput() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseToRequest = """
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
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseToRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("POST /isCloseTo with null input returns 400")
    public void testIsCloseTo_NullInput() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseRequest = """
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
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isCloseTo with NaN input returns 400")
    public void testIsCloseTo_NaNInput() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseRequest = """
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
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isCloseTo with missing field returns 400")
    public void testisCloseTo_MissingInput() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isCloseTo with longitude out of range returns 400")
    public void testisCloseTo_LngOutOfRange() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": 180.00000000001,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isCloseTo with latitude out of range returns 400")
    public void testisCloseTo_LatOutOfRange() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": -90.00000000001
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseRequest))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /isCloseTo with malformed JSON input returns 400")
    public void testIsCloseTo_MalformedInput() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseToRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    ,
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseToRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isCloseTo with wrong field name returns 400")
    public void testIsCloseTo_WrongFieldName() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseToRequest = """
                {
                    "pos1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    },
                    "position2": {
                        "lng": -3.192473,
                        "lat": 55.942617
                    }
                }
            """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseToRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /isCloseTo ignores extra data returns 200 and correct response")
    public void testIsCloseTo_ExtraData() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseToRequest = """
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
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseToRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("POST /isCloseTo input with duplicated key process last key-value, returns 200 and correct response")
    public void testIsCloseTo_DuplicatedKey() throws Exception {
        when(geometricService.isCloseTo(any(LngLatPairRequest.class))).thenReturn(false);

        String isCloseToRequest = """
                {
                     "position1": {
                         "lng": -3.192473,
                         "lat": 55.946233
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
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(isCloseToRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }



}
