package uk.ac.ed.acp.cw2.testsupport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uk.ac.ed.acp.cw2.dto.CalcDeliveryPathResponse;
import uk.ac.ed.acp.cw2.dto.Delivery;
import uk.ac.ed.acp.cw2.dto.Drone;
import uk.ac.ed.acp.cw2.dto.DronePath;
import uk.ac.ed.acp.cw2.dto.RestrictedAreaRequest;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * LO2 section 2.4.3/2.4.1: the path validator and the plan checker are oracles, and oracles are
 * code too and could have bugs - so they are tested here with a path that contains a known corner
 * cut and a plan with one move too many, exactly as LO2 says. Both must be rejected.
 */
public class OracleSelfTest {

    @Test
    @DisplayName("PathValidator rejects a path with a known corner cut")
    void pathValidator_rejectsKnownCornerCut() {
        List<LngLat> square = List.of(
                new LngLat(0.0, 0.0),
                new LngLat(0.0, 2.0),
                new LngLat(2.0, 2.0),
                new LngLat(2.0, 0.0),
                new LngLat(0.0, 0.0)
        );
        RestrictedAreaRequest area = RestrictedAreaRequest.builder().name("sq").id(1).vertices(square).build();

        // A single STEP-length move, due east (angle 0, a multiple of 22.5), landing exactly on
        // the square's (0,0) corner - a known corner cut.
        List<LngLat> path = List.of(new LngLat(-PathValidator.STEP, 0.0), new LngLat(0.0, 0.0));

        PathValidator.ValidationResult result = PathValidator.validate(path, List.of(area));

        assertFalse(result.valid(), "Expected the validator to reject a move landing exactly on a region's corner");
    }

    @Test
    @DisplayName("PlanChecker rejects a plan with one move too many")
    void planChecker_rejectsOneMoveTooMany() {
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 5, 0.0, 0.0, 0.0); // maxMoves = 5

        // 7 points -> 6 moves, one more than maxMoves (5).
        List<LngLat> flightPath = List.of(
                new LngLat(0.0, 0.0), new LngLat(1.0, 0.0), new LngLat(2.0, 0.0), new LngLat(3.0, 0.0),
                new LngLat(4.0, 0.0), new LngLat(5.0, 0.0), new LngLat(6.0, 0.0)
        );
        Delivery delivery = new Delivery(null, flightPath);
        DronePath dronePath = new DronePath("D1", List.of(delivery));
        CalcDeliveryPathResponse response = new CalcDeliveryPathResponse(0.0, 6, List.of(dronePath));

        PlanChecker.PlanCheckResult result = PlanChecker.check(response, Map.of("D1", drone), Map.of());

        assertFalse(result.valid(), "Expected the plan checker to reject a plan using one move more than maxMoves");
    }
}
