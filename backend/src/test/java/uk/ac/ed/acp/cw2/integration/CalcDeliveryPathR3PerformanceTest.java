package uk.ac.ed.acp.cw2.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import uk.ac.ed.acp.cw2.dto.Drone;
import uk.ac.ed.acp.cw2.dto.DroneAtServicePoint;
import uk.ac.ed.acp.cw2.dto.MedDispatchRec;
import uk.ac.ed.acp.cw2.repository.IlpRepository;
import uk.ac.ed.acp.cw2.testsupport.IlpFixtures;
import uk.ac.ed.acp.cw2.testsupport.RandomDispatchGenerator;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * R3-S8 from LO2 section 2.1.5 (MQ1): "The service must respond to endpoint calls within 30
 * seconds. calcDeliveryPath is measured with up to 5 dispatches per request." This needs a real
 * HTTP round trip (not MockMvc, which bypasses the network/servlet-container stack entirely), so
 * it runs in its own class with webEnvironment = RANDOM_PORT and a real TestRestTemplate.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CalcDeliveryPathR3PerformanceTest {

    @MockitoBean
    private IlpRepository ilpRepository;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    @DisplayName("R3-S8: 5 runs each of 1 and 5 dispatches complete under 30s over real HTTP; timings recorded to CSV")
    void performanceTiming_recordedAndWithinLimit() throws Exception {
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 100000, 1.0, 1.0, 1.0);
        List<DroneAtServicePoint> atSp = List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours()));
        when(ilpRepository.getAllDrones()).thenReturn(List.of(drone));
        when(ilpRepository.getDronesForServicePoint())
                .thenReturn(List.of(IlpFixtures.dronesForServicePoint(1, atSp)));
        when(ilpRepository.getServicePoints()).thenReturn(IlpFixtures.standardServicePoints());
        when(ilpRepository.getRestrictedAreas()).thenReturn(List.of());

        Path csvPath = Path.of("target", "timing-results.csv");
        Files.createDirectories(csvPath.getParent());
        List<long[]> rows = new ArrayList<>(); // [dispatchCount, runIndex, elapsedMillis]

        Map<Integer, List<Long>> timesByCount = new LinkedHashMap<>();
        for (int dispatchCount : new int[]{1, 5}) {
            List<Long> times = new ArrayList<>();
            for (int run = 0; run < 5; run++) {
                List<MedDispatchRec> batch = buildDispatchBatch(dispatchCount, run);
                long start = System.nanoTime();
                ResponseEntity<String> resp = postViaRealHttp(batch);
                long elapsedMs = (System.nanoTime() - start) / 1_000_000;
                assertEquals(HttpStatus.OK, resp.getStatusCode());
                times.add(elapsedMs);
                rows.add(new long[]{dispatchCount, run, elapsedMs});
            }
            timesByCount.put(dispatchCount, times);
        }

        // Extra, unjudged data points above the 5-dispatch MQ1 scope, purely recorded for reference.
        for (int dispatchCount : new int[]{8, 12}) {
            List<MedDispatchRec> batch = buildDispatchBatch(dispatchCount, 0);
            long start = System.nanoTime();
            ResponseEntity<String> resp = postViaRealHttp(batch);
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            rows.add(new long[]{dispatchCount, 0, elapsedMs});
            System.out.println("R3-S8 extra (unjudged): " + dispatchCount + " dispatches -> " + elapsedMs
                    + " ms, status=" + resp.getStatusCode());
        }

        try (FileWriter writer = new FileWriter(csvPath.toFile())) {
            writer.write("dispatchCount,runIndex,elapsedMillis\n");
            for (long[] row : rows) {
                writer.write(row[0] + "," + row[1] + "," + row[2] + "\n");
            }
        }

        for (Map.Entry<Integer, List<Long>> entry : timesByCount.entrySet()) {
            List<Long> sorted = new ArrayList<>(entry.getValue());
            Collections.sort(sorted);
            double avg = sorted.stream().mapToLong(Long::longValue).average().orElse(0);
            long p95 = sorted.get((int) Math.min(sorted.size() - 1, Math.ceil(sorted.size() * 0.95) - 1));
            System.out.printf("R3-S8: dispatchCount=%d avgMs=%.1f p95Ms=%d allMs=%s%n",
                    entry.getKey(), avg, p95, sorted);
            for (long ms : entry.getValue()) {
                assertTrue(ms < 30_000, "Run with " + entry.getKey() + " dispatches took " + ms + "ms, exceeding 30s");
            }
        }
    }

    private ResponseEntity<String> postViaRealHttp(List<MedDispatchRec> dispatches) throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(dispatches), headers);
        return testRestTemplate.postForEntity("/api/v1/calcDeliveryPath", entity, String.class);
    }

    private List<MedDispatchRec> buildDispatchBatch(int count, int runIndex) {
        RandomDispatchGenerator gen = new RandomDispatchGenerator(1000L + runIndex);
        List<MedDispatchRec> batch = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            batch.add(gen.nextBatch().get(0));
        }
        return batch;
    }

    private static List<uk.ac.ed.acp.cw2.dto.DroneAvailability> everyDayAllHours() {
        return java.util.Arrays.stream(java.time.DayOfWeek.values())
                .map(day -> uk.ac.ed.acp.cw2.dto.DroneAvailability.builder()
                        .dayOfWeek(day).from(java.time.LocalTime.of(0, 0)).until(java.time.LocalTime.of(23, 59))
                        .build())
                .toList();
    }
}
