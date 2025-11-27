package uk.ac.ed.acp.cw2.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.acp.cw2.dto.NextPositionRequest;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.service.GeometricService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServiceController.class)
public class NextPositionControllerTest {

    @MockitoBean
    GeometricService geometricService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /nextPosition with valid input returns 200 and correct response")
    public void testNextPosition_ValidInput() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                             .thenReturn(new LngLat(-3.192366933982822, 55.946339066017174));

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
                .andExpect(content().string("{\"lng\":-3.192366933982822,\"lat\":55.946339066017174}"));
    }

    @Test
    @DisplayName("POST /nextPosition with null input returns 400")
    public void testNextPosition_NullInput() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": null,
                          "lat": 55.946233
                      },
                      "angle": null
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /nextPosition with missing field returns 400")
    public void testNextPosition_MissingInput() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      }
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /nextPosition with NaN input returns 400")
    public void testNextPosition_NaNInput() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": "NaN"
                      },
                      "angle": 45
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /nextPosition with longitude out of range returns 400")
    public void testNextPosition_LngOutOfRange() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": 181,
                          "lat": 55.946233
                      },
                      "angle": 45
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /nextPosition with latitude out of range returns 400")
    public void testNextPosition_LatOutOfRange() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": -91
                      },
                      "angle": 45
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /nextPosition with invalid angle returns 400")
    public void testNextPosition_InvalidAngle() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      },
                      "angle": 41
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /nextPosition with angle out of range returns 400")
    public void testNextPosition_AngleOutOfRange() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      },
                      "angle": 360
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /nextPosition with malformed JSON input returns 400")
    public void testNextPosition_MalformedInput() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      }
                      "angle": 45
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("POST /nextPosition with wrong field name returns 400")
    public void testNextPosition_WrongFieldName() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "point": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      },
                      "angle": 45
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /nextPosition ignores extra data returns 200 and correct response")
    public void testNextPosition_ExtraData() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                             .thenReturn(new LngLat(-3.192366933982822, 55.946339066017174));

        String nextPositionRequest = """
                {
                      "start": {
                          "lng": -3.192473,
                          "lat": 55.946233
                      },
                      "angle": 45,
                      "density": 200
                  }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPositionRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"lng\":-3.192366933982822,\"lat\":55.946339066017174}"));
    }

    @Test
    @DisplayName("POST /nextPosition input with duplicated key process last key-value, returns 200 and correct response")
    public void testNextPosition_DuplicatedKey() throws Exception {
        when(geometricService.nextPosition(any(NextPositionRequest.class)))
                .thenReturn(new LngLat(-3.19, 55.94));

        String nextPositionRequest = """
                {
                      "start": {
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
                .andExpect(content().string("{\"lng\":-3.19,\"lat\":55.94}"));
    }


}
