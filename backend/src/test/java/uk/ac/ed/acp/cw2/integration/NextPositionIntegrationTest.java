package uk.ac.ed.acp.cw2.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
public class NextPositionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final double TOLERANCE = 1e-12;

    @Test
    @DisplayName("/POST nextPosition end-to-end with valid input returns 200 and correct response")
    void testNextPositionEnd2End_ValidInput() throws Exception{
        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      },
                      "angle": 45
                  }
                """;

        mockMvc.perform(post("/api/v1/nextPosition")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nextPositionRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lng").value(closeTo(-3.192366933982822, TOLERANCE)))
                .andExpect(jsonPath("$.lat").value(closeTo(55.946339066017174, TOLERANCE)));
    }

    @Test
    @DisplayName("/POST nextPosition end-to-end duplicated key process last key-value, returns correct response")
    void testNextPositionEnd2End_DuplicatedKey() throws Exception{
        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.000000,
                          "lng": -3.192473,
                          "lat": 55.946233
                      },
                      "angle": 11,
                      "angle": 45
                  }
                """;

        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lng").value(closeTo(-3.192366933982822, TOLERANCE)))
                .andExpect(jsonPath("$.lat").value(closeTo(55.946339066017174, TOLERANCE)));
    }

    @Test
    @DisplayName("/POST nextPosition end-to-end with invalid input returns 400")
    void testNextPositionEnd2End_InvalidInput() throws Exception{
        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      },
                      "angle": 33
                  }
                """;

        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }
}
