package uk.ac.ed.acp.cw2.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.acp.cw2.repository.IlpRepository;
import uk.ac.ed.acp.cw2.testsupport.IlpFixtures;

import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * R2-I9 from LO2 section 2.1.4: controller, DroneService and JSON mapping working together,
 * against a stubbed fleet of 5 drones (IlpFixtures.standardFleet()).
 *
 * Fixture fleet (see IlpFixtures.standardFleet/standardDronesForServicePoints):
 *   D-NONE  cooling=false heating=false capacity=5.0  available every day all hours
 *   D-COOL  cooling=true  heating=false capacity=5.0  available every day all hours
 *   D-BOTH  cooling=true  heating=true  capacity=10.0 available every day all hours
 *   D-SMALL cooling=false heating=false capacity=3.0  available every day all hours
 *   D-MON   cooling=true  heating=true  capacity=10.0 available Monday 09:00-17:00 only
 *
 * Request below: capacity=4.0, no cooling/heating required, no date/time, no maxCost. Since
 * date/time are null, DroneService.availableDroneForMedByDateTime treats every drone's
 * availability as a match (dateMatches/timeMatches short-circuit true on null); since cooling/
 * heating aren't required, every drone passes that filter; since maxCost is null, the move/cost
 * estimate never rejects anyone. The only discriminator left is capacity, so only D-SMALL
 * (capacity 3.0 < 4.0) is excluded.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class DroneControllerR2IntegrationTest {

    @MockitoBean
    private IlpRepository ilpRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("R2-I9: POST /queryAvailableDrones with a stubbed fleet of 5 drones -> 200 and exactly the expected IDs")
    void queryAvailableDrones_stubbedFleet_returnsExpectedIds() throws Exception {
        when(ilpRepository.getAllDrones()).thenReturn(IlpFixtures.standardFleet());
        when(ilpRepository.getDronesForServicePoint()).thenReturn(IlpFixtures.standardDronesForServicePoints());
        when(ilpRepository.getServicePoints()).thenReturn(IlpFixtures.standardServicePoints());

        String requestBody = """
                [
                    {
                        "id": 1,
                        "delivery": { "lng": -3.192473, "lat": 55.946500 },
                        "requirements": { "capacity": 4.0 }
                    }
                ]
                """;

        String responseJson = mockMvc.perform(post("/api/v1/queryAvailableDrones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Set<String> expected = Set.of(
                IlpFixtures.DRONE_NO_TEMP, IlpFixtures.DRONE_COOLING, IlpFixtures.DRONE_BOTH, IlpFixtures.DRONE_MONDAY_ONLY
        );
        Set<String> actual = parseIdSet(responseJson);

        org.junit.jupiter.api.Assertions.assertEquals(expected, actual,
                "Only D-SMALL (capacity 3.0 < 4.0 required) should be excluded");
    }

    private static Set<String> parseIdSet(String json) throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        String[] ids = mapper.readValue(json, String[].class);
        return Set.of(ids);
    }
}
