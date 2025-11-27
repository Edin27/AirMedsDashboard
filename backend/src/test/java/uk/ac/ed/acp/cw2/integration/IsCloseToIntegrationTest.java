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
public class IsCloseToIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("/POST isCloseTo end-to-end with valid input returns 200 and correct response")
    void testIsCloseToEnd2End_ValidInput() throws Exception {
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
                .andExpect(jsonPath("$").isBoolean())
                .andExpect(content().string("false"));
    }


    @Test
    @DisplayName("/POST isCloseTo end-to-end duplicated key process last key-value, returns correct response")
    void testIsCloseToEnd2End_DuplicatedKey() throws Exception {
        String isCloseToRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233,
                        "lat": 55.942737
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
                .andExpect(jsonPath("$").isBoolean())
                .andExpect(content().string("true"));
    }

    @Test
    @DisplayName("/POST isCloseTo end-to-end with invalid input returns 400")
    void testIsCloseToEnd2End_InvalidInput() throws Exception {
        String isCloseToRequest = """
                {
                    "position1": {
                        "lng": -3.192473,
                        "lat": 55.946233
                    }
                }
                """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(isCloseToRequest))
                .andExpect(status().isBadRequest());
    }
}
