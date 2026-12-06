package uk.ac.ed.acp.cw2.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestTemplate;
import uk.ac.ed.acp.cw2.dto.RestrictedAreaRequest;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.repository.IlpRepository;

import java.net.SocketTimeoutException;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

/**
 * R1-I1 to R1-I4: fault injection on /restricted-areas (LO4 gap G2, LO5 RV1 and SF8).
 * A failed zone download must never lead to a path through a no-fly zone.
 */
class RestrictedAreasFaultInjectionTest {

    private static final String ILP = "http://ilp.test";

    // A square no-fly zone lying directly between START and GOAL
    private static final List<LngLat> ZONE = List.of(
            new LngLat(-3.1880, 55.9430), new LngLat(-3.1860, 55.9430),
            new LngLat(-3.1860, 55.9450), new LngLat(-3.1880, 55.9450),
            new LngLat(-3.1880, 55.9430));

    private static final String ZONE_JSON = """
            [{"name":"Test zone","id":1,"vertices":[
              {"lng":-3.1880,"lat":55.9430},{"lng":-3.1860,"lat":55.9430},
              {"lng":-3.1860,"lat":55.9450},{"lng":-3.1880,"lat":55.9450},
              {"lng":-3.1880,"lat":55.9430}]}]
            """;

    private static final LngLat START = new LngLat(-3.1900, 55.9440);
    private static final LngLat GOAL  = new LngLat(-3.1840, 55.9440);

    private MockRestServiceServer server;
    private IlpRepository repository;
    private PathService pathService;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        repository = new IlpRepository(ILP, restTemplate);
        GeometricService geometry = new GeometricService();
        pathService = new PathService(repository, geometry, new DroneService(repository, geometry));
    }

    /** Oracle: checks every move against the REAL zone, whatever the service downloaded. */
    private boolean pathIsSafe(List<LngLat> path) {
        RestrictedAreaRequest zone = new RestrictedAreaRequest("Test zone", 1, ZONE);
        for (int i = 1; i < path.size(); i++) {
            if (!pathService.isValidMove(path.get(i - 1), path.get(i), List.of(zone))) {
                return false;
            }
        }
        return true;
    }

    @Test
    @DisplayName("R1-I0 control: zones load correctly, path goes around the zone")
    void control_zonesLoaded_pathAvoidsZone() {
        server.expect(requestTo(ILP + "/restricted-areas"))
              .andExpect(method(HttpMethod.GET))
              .andRespond(withSuccess(ZONE_JSON, MediaType.APPLICATION_JSON));

        List<LngLat> path = pathService.findGreedyPathCached(START, GOAL);

        assertFalse(path.isEmpty(), "a route should exist when zones are known");
        assertTrue(pathIsSafe(path), "route must avoid the zone");
        server.verify();
    }

    static Stream<Arguments> failures() {
        return Stream.of(
            Arguments.of("R1-I1 server error 500", withServerError()),
            Arguments.of("R1-I2 timeout", withException(new SocketTimeoutException("timeout"))),
            Arguments.of("R1-I3 broken JSON", withSuccess("{not json", MediaType.APPLICATION_JSON)),
            Arguments.of("R1-I4 null body", withSuccess("null", MediaType.APPLICATION_JSON))
        );
    }

    @ParameterizedTest(name = "{0}: planner must refuse, never fly through the zone")
    @MethodSource("failures")
    void zoneDownloadFails_plannerMustNotFlyThroughZone(String name, ResponseCreator failure) {
        server.expect(requestTo(ILP + "/restricted-areas"))
              .andExpect(method(HttpMethod.GET))
              .andRespond(failure);

        List<LngLat> path = pathService.findGreedyPathCached(START, GOAL);

        assertTrue(path.isEmpty(),
                "when zones cannot be loaded the planner must refuse (empty path), "
                + "but it returned " + path.size() + " points, safe=" + pathIsSafe(path));
        server.verify();
    }
}
