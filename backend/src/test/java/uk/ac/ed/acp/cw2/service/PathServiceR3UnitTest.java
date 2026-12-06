package uk.ac.ed.acp.cw2.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uk.ac.ed.acp.cw2.dto.LngLatPairRequest;
import uk.ac.ed.acp.cw2.dto.NextPositionRequest;
import uk.ac.ed.acp.cw2.dto.RestrictedAreaRequest;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.repository.IlpRepository;
import uk.ac.ed.acp.cw2.testsupport.IlpFixtures;
import uk.ac.ed.acp.cw2.testsupport.PathValidator;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * R3-U1 to U3 from LO2 section 2.1.5: loop-boundary testing of findGreedyPath, checking FR14
 * (the search must always finish, returning a route or an empty result, never hanging).
 */
public class PathServiceR3UnitTest {

    private final GeometricService geometricService = new GeometricService();
    private final PathService pathService =
            new PathService(mock(IlpRepository.class), geometricService, mock(DroneService.class));

    @Test
    @DisplayName("R3-U1: starting point already close to the goal -> path with no moves, returns at once")
    void findGreedyPath_startAlreadyAtGoal() {
        LngLat point = new LngLat(-3.1900, 55.9450);

        List<LngLat> path = assertTimeout(Duration.ofSeconds(2),
                () -> pathService.findGreedyPath(point, point, Collections.emptyList()));

        assertEquals(1, path.size(), "No moves should be needed when start == goal");
        assertEquals(point, path.get(0));
    }

    @Test
    @DisplayName("R3-U2: goal exactly one move away -> exactly one move, loop runs once")
    void findGreedyPath_goalOneStepAway() {
        LngLat start = new LngLat(-3.1900, 55.9450);
        // Exactly one STEP east of start, using the production formula so the test is exact.
        LngLat destination = geometricService.nextPosition(new NextPositionRequest(start, 0.0));

        List<LngLat> path = assertTimeout(Duration.ofSeconds(2),
                () -> pathService.findGreedyPath(start, destination, Collections.emptyList()));

        assertEquals(2, path.size(), "Exactly one move expected");
        assertEquals(start, path.get(0));

        double dist = geometricService.distanceTo(new LngLatPairRequest(path.get(1), destination));
        assertTrue(dist < 1e-9, "Final point should coincide with the destination");
    }

    @Test
    @DisplayName("R3-U3: goal behind a U-shaped obstacle -> always finishes (valid path or empty), never hangs")
    void findGreedyPath_goalBehindUShapedObstacle_alwaysTerminates() {
        LngLat start = new LngLat(-3.2000, 55.9460);
        LngLat destination = new LngLat(-3.1900, 55.9460);
        List<RestrictedAreaRequest> areas = IlpFixtures.uShapedObstacle();

        List<LngLat> path = assertTimeout(Duration.ofSeconds(60),
                () -> pathService.findGreedyPath(start, destination, areas));

        if (path.isEmpty()) {
            return; // FR14 allows "no route" as a defined, finite outcome.
        }

        PathValidator.ValidationResult result = PathValidator.validate(path, areas);
        assertTrue(result.valid(), () -> "Path validator found an invalid move: " + result.reason());
    }
}
