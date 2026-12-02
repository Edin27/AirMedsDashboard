package uk.ac.ed.acp.cw2.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uk.ac.ed.acp.cw2.dto.RestrictedAreaRequest;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.repository.IlpRepository;
import uk.ac.ed.acp.cw2.testsupport.IlpFixtures;
import uk.ac.ed.acp.cw2.testsupport.PathValidator;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * R1-U1..U9 from LO2 section 2.1.3: PathService.isValidMove rejects a move whose end point is
 * inside a restricted area, or whose segment crosses one. Unit level: no Spring context needed,
 * these three methods only need a real GeometricService.
 */
public class PathServiceR1Test {

    private final PathService pathService =
            new PathService(mock(IlpRepository.class), new GeometricService(), mock(DroneService.class));

    // A simple axis-aligned square used by several lineIntersect/isValidMove cases.
    private static final List<LngLat> SQUARE = List.of(
            new LngLat(0.0, 0.0),
            new LngLat(0.0, 2.0),
            new LngLat(2.0, 2.0),
            new LngLat(2.0, 0.0),
            new LngLat(0.0, 0.0)
    );

    // --- lineIntersect: R1-U1 .. R1-U4 ---

    @Test
    @DisplayName("R1-U1: segment that clearly crosses one edge -> true")
    void lineIntersect_clearCross() {
        LngLat from = new LngLat(0.0, 0.0);
        LngLat to = new LngLat(2.0, 2.0);
        LngLat v1 = new LngLat(0.0, 2.0);
        LngLat v2 = new LngLat(2.0, 0.0);

        assertTrue(pathService.lineIntersect(from, to, v1, v2));
    }

    @Test
    @DisplayName("R1-U2: segment that passes exactly through a vertex -> true")
    void lineIntersect_throughVertex() {
        LngLat from = new LngLat(0.0, 0.0);
        LngLat to = new LngLat(2.0, 2.0);
        LngLat v1 = new LngLat(1.0, 1.0); // sits exactly on the from->to line
        LngLat v2 = new LngLat(1.0, 3.0);

        assertTrue(pathService.lineIntersect(from, to, v1, v2));
    }

    @Test
    @DisplayName("R1-U3: segment that runs along an edge (collinear, overlapping) -> true")
    void lineIntersect_collinearOverlap() {
        LngLat from = new LngLat(0.0, 0.0);
        LngLat to = new LngLat(2.0, 2.0);
        LngLat v1 = new LngLat(0.5, 0.5);
        LngLat v2 = new LngLat(1.5, 1.5);

        assertTrue(pathService.lineIntersect(from, to, v1, v2));
    }

    @Test
    @DisplayName("R1-U4: segment parallel to an edge, one step away -> false")
    void lineIntersect_parallelNoCross() {
        LngLat from = new LngLat(0.0, 0.0);
        LngLat to = new LngLat(2.0, 2.0);
        LngLat v1 = new LngLat(0.0, 1.0);
        LngLat v2 = new LngLat(2.0, 3.0);

        assertFalse(pathService.lineIntersect(from, to, v1, v2));
    }

    // R1-U2/U3 cover the region's vertex (v1/v2) landing on the move's own line. These two cover
    // the opposite touching case: the move's OWN endpoint (from/to) landing exactly on the
    // region's edge, between its two vertices rather than at one of them. Added to close a JaCoCo
    // branch-coverage gap on PathService.lineIntersect's abs(orient3)/abs(orient4) checks - risk K2
    // in the LO2 risk register ("random tests never hit an exact vertex/edge, so coverage shows
    // touching branches never run") predicted exactly this gap.
    @Test
    @DisplayName("R1-U10: segment's own start point sits exactly on an edge's border (not a vertex) -> true")
    void lineIntersect_fromOnEdgeBorder() {
        LngLat from = new LngLat(1.0, 0.0); // midpoint of the edge below
        LngLat to = new LngLat(1.0, -1.0); // moves straight away from the edge
        LngLat v1 = new LngLat(0.0, 0.0);
        LngLat v2 = new LngLat(2.0, 0.0);

        assertTrue(pathService.lineIntersect(from, to, v1, v2));
    }

    @Test
    @DisplayName("R1-U11: segment's own end point sits exactly on an edge's border (not a vertex) -> true")
    void lineIntersect_toOnEdgeBorder() {
        LngLat from = new LngLat(1.0, -1.0); // starts away from the edge
        LngLat to = new LngLat(1.0, 0.0); // ends exactly on the midpoint of the edge below
        LngLat v1 = new LngLat(0.0, 0.0);
        LngLat v2 = new LngLat(2.0, 0.0);

        assertTrue(pathService.lineIntersect(from, to, v1, v2));
    }

    // --- isValidMove: R1-U5 .. R1-U7 ---

    @Test
    @DisplayName("R1-U5: both ends outside, segment clips a corner -> false")
    void isValidMove_clipsCorner() {
        // Midpoint of (1,3)->(3,1) is exactly (2,2), the square's corner; both endpoints are outside.
        LngLat from = new LngLat(1.0, 3.0);
        LngLat to = new LngLat(3.0, 1.0);
        RestrictedAreaRequest area = RestrictedAreaRequest.builder().name("sq").id(1).vertices(SQUARE).build();

        assertFalse(pathService.isValidMove(from, to, List.of(area)));
    }

    @Test
    @DisplayName("R1-U6: end point inside the region -> false")
    void isValidMove_endpointInside() {
        LngLat from = new LngLat(5.0, 5.0);
        LngLat to = new LngLat(1.0, 1.0);
        RestrictedAreaRequest area = RestrictedAreaRequest.builder().name("sq").id(1).vertices(SQUARE).build();

        assertFalse(pathService.isValidMove(from, to, List.of(area)));
    }

    @Test
    @DisplayName("R1-U7: move fully outside every region -> true")
    void isValidMove_fullyOutside() {
        LngLat from = new LngLat(5.0, 5.0);
        LngLat to = new LngLat(6.0, 6.0);
        RestrictedAreaRequest area = RestrictedAreaRequest.builder().name("sq").id(1).vertices(SQUARE).build();

        assertTrue(pathService.isValidMove(from, to, List.of(area)));
    }

    // --- findGreedyPath: R1-U8, R1-U9 ---

    @Test
    @DisplayName("R1-U8: start and goal on opposite sides of a rectangle -> valid detour path")
    void findGreedyPath_detoursAroundRectangle() {
        LngLat start = new LngLat(-3.1970, 55.9460);
        LngLat destination = new LngLat(-3.1930, 55.9460);
        List<RestrictedAreaRequest> areas = List.of(
                IlpFixtures.rectangle("mid-block", 1, -3.1960, 55.9455, -3.1940, 55.9465)
        );

        List<LngLat> path = assertTimeout(Duration.ofSeconds(30),
                () -> pathService.findGreedyPath(start, destination, areas));

        assertFalse(path.isEmpty(), "Expected a non-empty detour path");

        PathValidator.ValidationResult result = PathValidator.validate(path, areas);
        assertTrue(result.valid(), () -> "Path validator found an invalid move: " + result.reason());

        LngLat last = path.get(path.size() - 1);
        double dLng = last.lng() - destination.lng();
        double dLat = last.lat() - destination.lat();
        double dist = Math.sqrt(dLng * dLng + dLat * dLat);
        assertTrue(dist < PathService.STEP, "Last point should be close to the destination, was " + dist + " away");
    }

    @Test
    @DisplayName("R1-U9: goal inside a restricted area -> empty path, no exception, finishes within time limit")
    void findGreedyPath_goalInsideRestrictedArea_returnsEmptyWithinTimeLimit() {
        LngLat start = new LngLat(-3.1990, 55.9460);
        // Destination deep inside a sizeable restricted area so it can never be approached.
        List<RestrictedAreaRequest> areas = List.of(
                IlpFixtures.rectangle("blocking-zone", 1, -3.1970, 55.9440, -3.1900, 55.9480)
        );
        LngLat destination = new LngLat(-3.1935, 55.9460); // centre of the zone above

        // LO2 only asks for "within the time limit" without naming a number for this unit-level
        // test (that strict 30s target is MQ1's, for the full calcDeliveryPath endpoint, tested at
        // system level in R3-S9/R3-S10). findGreedyPath's safety cap is 50,000 iterations (not the
        // 10,000,000 an earlier draft assumed), so an unreachable destination like this one now
        // finishes in well under a minute - the generous bound below just keeps this test from
        // being flaky on a slow CI runner, while still enforcing "finishes, no exception, no
        // endless loop" (FR14).
        List<LngLat> path = assertTimeout(Duration.ofMinutes(1),
                () -> pathService.findGreedyPath(start, destination, areas));

        assertTrue(path.isEmpty(), "Expected an empty path when the goal is unreachable inside a restricted area");
    }
}
