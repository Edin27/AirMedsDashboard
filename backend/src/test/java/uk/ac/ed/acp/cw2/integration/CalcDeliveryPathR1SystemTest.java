package uk.ac.ed.acp.cw2.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.acp.cw2.dto.*;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.repository.IlpRepository;
import uk.ac.ed.acp.cw2.testsupport.IlpFixtures;
import uk.ac.ed.acp.cw2.testsupport.PathValidator;
import uk.ac.ed.acp.cw2.testsupport.RandomDispatchGenerator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * R1-S1 and R1-S2 from LO2 section 2.1.3.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class CalcDeliveryPathR1SystemTest {

    @MockitoBean
    private IlpRepository ilpRepository;

    @Autowired
    private MockMvc mockMvc;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private void stub(List<Drone> drones, List<DroneAtServicePoint> atSp, List<RestrictedAreaRequest> areas) {
        when(ilpRepository.getAllDrones()).thenReturn(drones);
        when(ilpRepository.getDronesForServicePoint())
                .thenReturn(List.of(IlpFixtures.dronesForServicePoint(1, atSp)));
        when(ilpRepository.getServicePoints()).thenReturn(IlpFixtures.standardServicePoints());
        when(ilpRepository.getRestrictedAreas()).thenReturn(areas);
    }

    private static List<DroneAvailability> everyDayAllHours() {
        return java.util.Arrays.stream(DayOfWeek.values())
                .map(day -> DroneAvailability.builder()
                        .dayOfWeek(day).from(LocalTime.of(0, 0)).until(LocalTime.of(23, 59))
                        .build())
                .toList();
    }

    /**
     * R1-S1 is explicitly a MANUAL visual check in LO2 ("The generated paths will be displayed
     * alongside actual restricted areas and manually inspected... provides a visual validation of
     * the system's behaviour from a human perspective"). This test automates everything that CAN
     * be automated (the request succeeds, the output is syntactically valid GeoJSON with the
     * expected feature count) and writes the result to target/manual-check/r1-s1.geojson for a
     * human to actually open in geojson.io alongside the restricted-area coordinates below - it
     * does not and cannot automate the "does this look right" judgement itself.
     */
    @Test
    @DisplayName("R1-S1: calcDeliveryPathAsGeoJson produces valid GeoJSON for manual visual inspection (MANUAL CHECK - see target/manual-check/r1-s1.geojson)")
    void geoJsonOutput_isWellFormed_andSavedForManualInspection() throws Exception {
        LngLat delivery = new LngLat(-3.1930, 55.9460);
        RestrictedAreaRequest area = IlpFixtures.rectangle("george-square-block", 1, -3.1960, 55.9455, -3.1940, 55.9465);
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, 1.0, 1.0, 1.0);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of(area));

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, delivery, 1.0, false, false, null);
        String requestBody = MAPPER.writeValueAsString(List.of(dispatch));

        String geoJson = mockMvc.perform(post("/api/v1/calcDeliveryPathAsGeoJson")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode root = MAPPER.readTree(geoJson);
        assertEquals("FeatureCollection", root.get("type").asText());
        assertTrue(root.get("features").isArray());
        assertEquals(1, root.get("features").size(), "Expected exactly one feature (one drone's combined flight path)");
        assertEquals("Feature", root.get("features").get(0).get("type").asText());
        assertEquals("LineString", root.get("features").get(0).get("geometry").get("type").asText());

        Path outDir = Path.of("target", "manual-check");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("r1-s1.geojson");
        Files.writeString(outFile, geoJson);
        System.out.println("R1-S1 (MANUAL CHECK NEEDED): GeoJSON written to " + outFile.toAbsolutePath()
                + " - open it in geojson.io alongside restricted area 'george-square-block' "
                + "(corners -3.1960,55.9455 to -3.1940,55.9465) and visually confirm the path "
                + "goes around it, not through it. This is a manual judgement step per LO2 - "
                + "passing the assertions above does not by itself confirm the path looks correct.");
    }

    /**
     * R1-S2: 1000 random requests (1-5 dispatches each, fixed seed 42), every returned flight path
     * validated by the independent PathValidator oracle. Statistical test per LO2/LO3 - "zero
     * failures in 1000" is the target; this measures real wall-clock time and the real failure
     * count rather than assuming either.
     */
    @Test
    @DisplayName("R1-S2: 1000 random requests -> zero invalid moves across every returned path")
    void thousandRandomRequests_zeroInvalidMoves() throws Exception {
        Drone drone = IlpFixtures.drone("D1", 100.0, true, true, 1000, 1.0, 1.0, 1.0);
        // IMPORTANT: uShapedObstacle() sits entirely west of RandomDispatchGenerator's bounding box
        // (its eastmost edge is lng -3.1920, the box starts at -3.1900), so no random destination
        // can ever land inside it or be fully enclosed by it. That's deliberate: measured
        // separately (see PathServiceR1Test's R1-U9), a genuinely unreachable destination costs
        // ~187s via findGreedyPath's 10,000,000-iteration safety cap. An obstacle that overlapped
        // the random box - even by a few percent of its area - would risk trapping a chunk of the
        // ~5000 individual delivery points generated across 1000 batches and blow this test's
        // runtime out to hours. Do not add an obstacle here that overlaps lng[-3.19,-3.16] x
        // lat[55.94,55.95] without re-checking that risk.
        List<RestrictedAreaRequest> areas = List.copyOf(IlpFixtures.uShapedObstacle());
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), areas);

        RandomDispatchGenerator generator = new RandomDispatchGenerator(RandomDispatchGenerator.DEFAULT_SEED);

        int totalBatches = 1000;
        int invalidMoveCount = 0;
        int totalPathsChecked = 0;
        List<String> failures = new ArrayList<>();
        long start = System.nanoTime();

        for (int i = 0; i < totalBatches; i++) {
            List<MedDispatchRec> batch = generator.nextBatch();
            String requestBody = MAPPER.writeValueAsString(batch);

            String json = mockMvc.perform(post("/api/v1/calcDeliveryPath")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            CalcDeliveryPathResponse response = MAPPER.readValue(json, CalcDeliveryPathResponse.class);

            for (DronePath dronePath : response.dronePaths()) {
                for (Delivery d : dronePath.deliveries()) {
                    totalPathsChecked++;
                    PathValidator.ValidationResult result = PathValidator.validate(d.flightPath(), areas);
                    if (!result.valid()) {
                        invalidMoveCount++;
                        if (failures.size() < 20) {
                            failures.add("batch " + i + " drone " + dronePath.droneId() + " delivery "
                                    + d.deliveryId() + ": " + result.reason());
                        }
                    }
                }
            }
        }

        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("R1-S2: checked %d batches, %d flight-path segments, in %d ms, %d invalid moves found%n",
                totalBatches, totalPathsChecked, elapsedMs, invalidMoveCount);
        if (!failures.isEmpty()) {
            System.out.println("R1-S2 first failures:\n" + String.join("\n", failures));
        }

        assertEquals(0, invalidMoveCount,
                "Expected zero invalid moves across " + totalPathsChecked + " flight-path segments from "
                        + totalBatches + " random requests; see printed failures above for details");
    }
}
