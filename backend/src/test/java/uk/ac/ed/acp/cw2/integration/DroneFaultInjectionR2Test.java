package uk.ac.ed.acp.cw2.integration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import uk.ac.ed.acp.cw2.repository.IlpRepository;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * R2-I10 from LO2 section 2.1.4 (FR16): with the REAL IlpRepository (not mocked) backed by a
 * MockRestServiceServer standing in for the ILP service, a server error, a transport failure, a
 * malformed body, or a drone missing its capability field must all still yield a defined 200 with
 * no unhandled exception - never a 5xx/4xx and never an "Unexpected error" bubbling out of
 * GlobalExceptionHandler's generic handler.
 *
 * The ilpEndpoint bean normally reads System.getenv("ILP_ENDPOINT") with a hardcoded live-URL
 * fallback, which can't be overridden per-test via an env var, so FakeIlpEndpointConfig below
 * replaces it with a @Primary bean pointing at a fixed dummy URL that MockRestServiceServer
 * intercepts.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(DroneFaultInjectionR2Test.FakeIlpEndpointConfig.class)
public class DroneFaultInjectionR2Test {

    private static final String BASE_URL = "http://fake-ilp-test";

    @TestConfiguration
    static class FakeIlpEndpointConfig {
        @Bean
        @Primary
        public String fakeIlpEndpoint() {
            return BASE_URL;
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private String ilpEndpoint;

    @Autowired
    private IlpRepository ilpRepository;

    private MockRestServiceServer mockServer;

    private static final String DISPATCH_BODY = """
            [
                {
                    "id": 1,
                    "delivery": { "lng": -3.192473, "lat": 55.946500 },
                    "requirements": { "capacity": 1.0 }
                }
            ]
            """;

    @BeforeEach
    void setUp() {
        // Sanity check the @Primary override actually took effect before relying on it.
        org.junit.jupiter.api.Assertions.assertEquals(BASE_URL, ilpEndpoint,
                "The @Primary fakeIlpEndpoint bean did not win over the real ilpEndpoint bean");
        mockServer = MockRestServiceServer.bindTo(restTemplate).ignoreExpectOrder(true).build();
    }

    @AfterEach
    void verifyNoUnexpectedCalls() {
        mockServer.verify();
    }

    @Test
    @DisplayName("R2-I10a: ILP service returns 500 for /drones and /drones-for-service-points -> 200 with a defined (empty) result")
    void ilpServerError_returns200WithDefinedResult() throws Exception {
        long failuresBefore = ilpRepository.getFailureCount();

        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones-for-service-points"))
                .andRespond(withServerError());
        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones"))
                .andRespond(withServerError());

        mockMvc.perform(post("/api/v1/queryAvailableDrones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DISPATCH_BODY))
                .andExpect(status().isOk());

        assertTrue(ilpRepository.getFailureCount() > failuresBefore,
                "Expected IlpRepository's failure count to go up after a server-error response (risk K4)");
    }

    @Test
    @DisplayName("R2-I10b: ILP service connection fails (simulated timeout/IOException) -> 200 with a defined (empty) result")
    void ilpConnectionFailure_returns200WithDefinedResult() throws Exception {
        long failuresBefore = ilpRepository.getFailureCount();

        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones-for-service-points"))
                .andRespond(request -> { throw new IOException("simulated timeout"); });
        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones"))
                .andRespond(request -> { throw new IOException("simulated timeout"); });

        mockMvc.perform(post("/api/v1/queryAvailableDrones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DISPATCH_BODY))
                .andExpect(status().isOk());

        assertTrue(ilpRepository.getFailureCount() > failuresBefore,
                "Expected IlpRepository's failure count to go up after a connection failure (risk K4)");
    }

    @Test
    @DisplayName("R2-I10c: ILP service returns malformed JSON, service replies 200 with a defined empty result")
    void malformedJson_returns200WithDefinedResult() throws Exception {
        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones-for-service-points"))
                .andRespond(withSuccess("{ this is not valid json [[[", MediaType.APPLICATION_JSON));
        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones"))
                .andRespond(withSuccess("{ this is not valid json [[[", MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/v1/queryAvailableDrones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DISPATCH_BODY))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("R2-I10d: a drone JSON response missing the capability field -> expected 200 with a defined result "
            + "(LO3 claims this fault (F2) was already fixed - this test checks whether that is actually true)")
    void droneWithMissingCapability_returns200WithDefinedResult() throws Exception {
        String dronesForServicePointsJson = """
                [
                    {
                        "servicePointId": 1,
                        "drones": [
                            {
                                "id": "D1",
                                "availability": [
                                    { "dayOfWeek": "MONDAY", "from": "00:00:00", "until": "23:59:00" },
                                    { "dayOfWeek": "TUESDAY", "from": "00:00:00", "until": "23:59:00" },
                                    { "dayOfWeek": "WEDNESDAY", "from": "00:00:00", "until": "23:59:00" },
                                    { "dayOfWeek": "THURSDAY", "from": "00:00:00", "until": "23:59:00" },
                                    { "dayOfWeek": "FRIDAY", "from": "00:00:00", "until": "23:59:00" },
                                    { "dayOfWeek": "SATURDAY", "from": "00:00:00", "until": "23:59:00" },
                                    { "dayOfWeek": "SUNDAY", "from": "00:00:00", "until": "23:59:00" }
                                ]
                            }
                        ]
                    }
                ]
                """;
        // Note: no "capability" key at all - Jackson leaves Drone.capability() as null.
        String dronesJson = """
                [
                    { "id": "D1", "name": "no-capability-drone" }
                ]
                """;
        String servicePointsJson = """
                [
                    { "name": "George Square", "id": 1, "location": { "lng": -3.192473, "lat": 55.946233 } }
                ]
                """;

        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones-for-service-points"))
                .andRespond(withSuccess(dronesForServicePointsJson, MediaType.APPLICATION_JSON));
        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/drones"))
                .andRespond(withSuccess(dronesJson, MediaType.APPLICATION_JSON));
        mockServer.expect(ExpectedCount.manyTimes(), requestTo(BASE_URL + "/service-points"))
                .andRespond(withSuccess(servicePointsJson, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/v1/queryAvailableDrones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DISPATCH_BODY))
                .andExpect(status().isOk());
    }
}
