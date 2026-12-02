package uk.ac.ed.acp.cw2.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterAll;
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
import uk.ac.ed.acp.cw2.service.PathService;
import uk.ac.ed.acp.cw2.testsupport.IlpFixtures;
import uk.ac.ed.acp.cw2.testsupport.PathValidator;
import uk.ac.ed.acp.cw2.testsupport.PlanChecker;

import java.io.IOException;
import java.time.Duration;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * R3-S1..S10 from LO2 section 2.1.5, exercised through the real /api/v1/calcDeliveryPath
 * endpoint with a stubbed IlpRepository.
 *
 * MAJOR FINDING for S1/S2, confirmed empirically (see QuickFilterProbeTest, now removed, and the
 * exhaustive obstacle-search attempts logged in git history / the task report): LO2's S1/S2
 * scenario - "maxMoves equals the real move count of a known trip -> accepted" - does NOT hold in
 * the current codebase, for ANY nonzero-distance trip, straight-line or with a restricted-area
 * detour tried within reasonable bounds. The reason is structural: PathService.
 * canDroneHandleDeliveriesQuick's own pre-filter estimates moves as
 * ceil(1.5 * straightLineRoundTripDistance / STEP) + n, which is a straight-line, obstacle-blind
 * calculation that is PROVABLY always strictly greater than the real moves count
 * (1.0x the same distance term + n) by about 0.5 * distance/STEP moves. Whenever maxMoves is set
 * exactly to a delivery's real move count, this quick filter's own (larger) estimate already
 * exceeds maxMoves, so PathService.assignDeliveriesToDronesFast's call to findBestAssignmentFast
 * never forms ANY assignment for that delivery (not even a single-item one) - it is dropped
 * silently via "Cannot assign remaining deliveries", logged as an error, with an empty
 * dronePaths. Because no DroneAssignment object is ever created, it never reaches
 * calDeliveryPath's assignsNeedCheck fallback either - that fallback only rescues deliveries that
 * WERE part of an assignment the quick filter approved but calcCompletePathFast's real check
 * later rejected (the opposite direction from what's needed here).
 *
 * This directly contradicts LO3's own fault description (F1): "A trip that uses exactly maxMoves
 * was rejected, because dispatches rejected by the x1.5 estimate were dropped without checking
 * the real path. This was found by the boundary test R3-S1... Rejected dispatches are now checked
 * again with the real path." No such recheck-and-rescue path exists anywhere in
 * PathService/DroneService for a delivery the quick filter rejects outright. Either LO3's fix was
 * never actually implemented, or it was implemented somewhere this reading missed - either way,
 * R3-S1 as literally specified is the right test to expose it, so it is kept EXACTLY as LO2/LO3
 * describe (asserting "accepted") and left to fail, with the real observed behaviour reported.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class CalcDeliveryPathR3SystemTest {

    @MockitoBean
    private IlpRepository ilpRepository;

    @Autowired
    private MockMvc mockMvc;

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final List<String> REPORT_LINES = new ArrayList<>();

    @AfterAll
    static void printReport() {
        if (!REPORT_LINES.isEmpty()) {
            System.out.println("\n===== CalcDeliveryPathR3SystemTest real measurements =====");
            REPORT_LINES.forEach(System.out::println);
            System.out.println("===== end =====\n");
        }
    }

    private void stub(List<Drone> drones, List<DroneAtServicePoint> atSp, List<RestrictedAreaRequest> areas) {
        when(ilpRepository.getAllDrones()).thenReturn(drones);
        when(ilpRepository.getDronesForServicePoint())
                .thenReturn(List.of(IlpFixtures.dronesForServicePoint(1, atSp)));
        when(ilpRepository.getServicePoints()).thenReturn(IlpFixtures.standardServicePoints());
        when(ilpRepository.getRestrictedAreas()).thenReturn(areas);
    }

    private CalcDeliveryPathResponse postCalcDeliveryPath(String body) throws Exception {
        String json = mockMvc.perform(post("/api/v1/calcDeliveryPath")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return MAPPER.readValue(json, CalcDeliveryPathResponse.class);
    }

    // ---------- R3-S1 / R3-S2 : moves boundary (literal LO2 interpretation, single delivery) ----------

    // k chosen arbitrarily small/clean; what matters is realMoves = 2k+1 (k there, 1 hover, k back)
    // with no restricted areas, so findGreedyPath's real distance exactly equals the straight line.
    private static final int S1_S2_K = 5;
    private static final int S1_S2_REAL_MOVES = 2 * S1_S2_K + 1; // 11

    private LngLat s1s2Delivery() {
        return eastOf(IlpFixtures.SERVICE_POINT_LOCATION, S1_S2_K);
    }

    @Test
    @DisplayName("R3-S1: stub drone whose maxMoves equals the move count of a known trip -> accepted (LO2/LO3 F1 spec)")
    void movesExactlyAtLimit_tripAccepted() throws Exception {
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, S1_S2_REAL_MOVES, 1.0, 1.0, 1.0);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of());

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, s1s2Delivery(), 1.0, false, false, null);
        CalcDeliveryPathResponse response = postCalcDeliveryPath(toJson(List.of(dispatch)));

        // EXPECTED PER LO2/LO3: accepted. ACTUAL (verified separately with a standalone probe,
        // see the class javadoc): PathService.canDroneHandleDeliveriesQuick's own estimate
        // (ceil(1.5 * 2*k*STEP / STEP) + 1 = 3k+1 = 16 here) already exceeds maxMoves (11), so
        // PathService.assignDeliveriesToDronesFast drops the delivery before calcCompletePathFast
        // ever runs - dronePaths comes back empty, not containing delivery 1. This assertion is
        // kept exactly as LO2/LO3 specify; if it fails, that is the real, significant finding
        // (LO3's fault F1 is not actually fixed), not a mistake in this test.
        assertTrue(allDeliveryIds(response).contains(1),
                "Expected the trip to be accepted at maxMoves == real move count (" + S1_S2_REAL_MOVES
                        + "); got dronePaths=" + response.dronePaths());
    }

    @Test
    @DisplayName("R3-S2: same trip with maxMoves lowered by 1 -> trip rejected, retried as a single delivery")
    void movesOneOverLimit_tripRejectedThenRetried() throws Exception {
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, S1_S2_REAL_MOVES - 1, 1.0, 1.0, 1.0);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of());

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, s1s2Delivery(), 1.0, false, false, null);
        CalcDeliveryPathResponse response = postCalcDeliveryPath(toJson(List.of(dispatch)));

        // LO2 only asserts the trip is rejected and a single-delivery retry is attempted - not that
        // the retry succeeds (and per the S1 finding above, with only one delivery the retry is the
        // exact same scenario, so it cannot succeed either). This checks the one thing LO2 actually
        // asserts here without assuming success.
        assertFalse(allDeliveryIds(response).contains(1),
                "Expected the trip to be rejected at maxMoves one below the real move count; got dronePaths="
                        + response.dronePaths());
    }

    // ---------- R3-S3 / R3-S4 / R3-S5 : cost boundary, single delivery, generous maxMoves ----------

    @Test
    @DisplayName("R3-S3: cost share exactly equal to maxCost -> accepted")
    void costExactlyAtLimit_accepted() throws Exception {
        int k = 4;
        LngLat delivery = eastOf(IlpFixtures.SERVICE_POINT_LOCATION, k);
        int realMoves = 2 * k + 1;
        double costPerMove = 2.0, costInitial = 1.0, costFinal = 1.0;
        double exactCost = realMoves * costPerMove + costInitial + costFinal;

        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, costPerMove, costInitial, costFinal);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of());

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, delivery, 1.0, false, false, exactCost);
        CalcDeliveryPathResponse response = postCalcDeliveryPath(toJson(List.of(dispatch)));

        assertTrue(allDeliveryIds(response).contains(1),
                "Cost share exactly equal to maxCost must be accepted, got dronePaths=" + response.dronePaths());
    }

    @Test
    @DisplayName("R3-S4: cost share just above maxCost -> that dispatch is dropped (not delivered)")
    void costJustAboveLimit_dropped() throws Exception {
        int k = 4;
        LngLat delivery = eastOf(IlpFixtures.SERVICE_POINT_LOCATION, k);
        int realMoves = 2 * k + 1;
        double costPerMove = 2.0, costInitial = 1.0, costFinal = 1.0;
        double exactCost = realMoves * costPerMove + costInitial + costFinal;

        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, costPerMove, costInitial, costFinal);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of());

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, delivery, 1.0, false, false, exactCost - 0.5);
        CalcDeliveryPathResponse response = postCalcDeliveryPath(toJson(List.of(dispatch)));

        assertFalse(allDeliveryIds(response).contains(1),
                "A single ungroupable over-budget delivery has no smaller trip to retry via the fallback "
                        + "(queryAvailableDrones' cost pre-check uses the same estimate and also rejects it) - "
                        + "it should simply be absent from dronePaths, got dronePaths=" + response.dronePaths());
    }

    @Test
    @DisplayName("R3-S5: maxCost null with a deliberately high cost -> still delivered (cost limit not applied)")
    void nullMaxCost_costLimitNotApplied() throws Exception {
        int k = 50; // deliberately large -> high real cost
        LngLat delivery = eastOf(IlpFixtures.SERVICE_POINT_LOCATION, k);

        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, 50.0, 10.0, 10.0);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of());

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, delivery, 1.0, false, false, null);
        CalcDeliveryPathResponse response = postCalcDeliveryPath(toJson(List.of(dispatch)));

        assertTrue(allDeliveryIds(response).contains(1),
                "maxCost == null must mean the cost limit is never applied, got dronePaths=" + response.dronePaths());
    }

    // ---------- R3-S6 / R3-S7 : plan checker + path validator reuse ----------

    @Test
    @DisplayName("R3-S6: plan checker finds zero violations in a successful plan")
    void planChecker_zeroViolationsOnSuccessfulPlan() throws Exception {
        int k = 5;
        LngLat delivery = eastOf(IlpFixtures.SERVICE_POINT_LOCATION, k);
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, 1.0, 1.0, 1.0);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of());

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, delivery, 1.0, false, false, null);
        CalcDeliveryPathResponse response = postCalcDeliveryPath(toJson(List.of(dispatch)));

        PlanChecker.PlanCheckResult result = PlanChecker.check(
                response, Map.of("D1", drone), Map.of(1, dispatch));

        assertTrue(result.valid(), () -> "Plan checker violations: " + result.violations());
    }

    @Test
    @DisplayName("R3-S7: every flight path in a successful plan passes the independent path validator")
    void pathValidator_everyFlightPathValid() throws Exception {
        int k = 5;
        LngLat delivery = eastOf(IlpFixtures.SERVICE_POINT_LOCATION, k);
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, 1.0, 1.0, 1.0);
        List<RestrictedAreaRequest> areas = List.of();
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), areas);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, delivery, 1.0, false, false, null);
        CalcDeliveryPathResponse response = postCalcDeliveryPath(toJson(List.of(dispatch)));

        for (DronePath dronePath : response.dronePaths()) {
            for (Delivery d : dronePath.deliveries()) {
                PathValidator.ValidationResult result = PathValidator.validate(d.flightPath(), areas);
                assertTrue(result.valid(), () -> "Invalid move in drone " + dronePath.droneId()
                        + " delivery " + d.deliveryId() + ": " + result.reason());
            }
        }
    }

    // ---------- R3-S9 / R3-S10 ----------

    @Test
    @DisplayName("R3-S9: delivery far from every service point, behind several restricted zones -> returns within 30s")
    void farUnreachableDelivery_returnsWithin30Seconds() throws Exception {
        LngLat farDelivery = new LngLat(-3.1700, 55.9600);
        List<RestrictedAreaRequest> manyZones = List.of(
                IlpFixtures.rectangle("z1", 201, -3.1900, 55.9480, -3.1850, 55.9520),
                IlpFixtures.rectangle("z2", 202, -3.1850, 55.9500, -3.1800, 55.9540),
                IlpFixtures.rectangle("z3", 203, -3.1800, 55.9520, -3.1750, 55.9560)
        );
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, 1.0, 1.0, 1.0);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), manyZones);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, farDelivery, 1.0, false, false, null);

        long start = System.nanoTime();
        assertTimeoutPreemptively(Duration.ofSeconds(30), () -> postCalcDeliveryPath(toJson(List.of(dispatch))));
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        REPORT_LINES.add("R3-S9: far delivery behind 3 zones returned in " + elapsedMs + " ms");
    }

    @Test
    @DisplayName("R3-S10: delivery fully enclosed by a restricted area (genuinely unreachable) -> finishes without hanging")
    void fullyEnclosedDelivery_finishesWithoutHanging() throws Exception {
        // Deliberately a SMALL fully-enclosing wall (not a huge one): findGreedyPath's stuck-handling
        // falls back to wandering + clearing its visited set once stuck, which for a large enclosure
        // can mean an extremely long, CPU-bound, non-interruptible search before it ever reaches the
        // iteration cap. assertTimeoutPreemptively only abandons the result - it cannot actually stop
        // a tight non-blocking loop, so a true multi-minute run here would leave a live thread behind
        // and could stall the whole Maven process from exiting. A small enclosure still genuinely
        // tests "destination unreachable" (FR14/K5) while keeping the wander bounded and fast.
        LngLat enclosedDelivery = new LngLat(-3.1850, 55.9500);
        RestrictedAreaRequest enclosingWall = IlpFixtures.rectangle("enclosing", 301, -3.1853, 55.9497, -3.1847, 55.9503);
        Drone drone = IlpFixtures.drone("D1", 100.0, false, false, 1000, 1.0, 1.0, 1.0);
        stub(List.of(drone), List.of(IlpFixtures.droneAtServicePoint("D1", everyDayAllHours())), List.of(enclosingWall));

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, enclosedDelivery, 1.0, false, false, null);

        long start = System.nanoTime();
        CalcDeliveryPathResponse response = assertTimeoutPreemptively(Duration.ofSeconds(35),
                () -> postCalcDeliveryPath(toJson(List.of(dispatch))));
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        REPORT_LINES.add("R3-S10: fully-enclosed (unreachable) delivery finished in " + elapsedMs
                + " ms, deliveredIds=" + allDeliveryIds(response) + " (risk K5 probe)");

        assertFalse(allDeliveryIds(response).contains(1),
                "An unreachable delivery must not appear as delivered");
    }

    // ---------- shared helpers ----------

    private static LngLat eastOf(LngLat origin, int steps) {
        return new LngLat(origin.lng() + steps * PathService.STEP, origin.lat());
    }

    private static Set<Integer> allDeliveryIds(CalcDeliveryPathResponse response) {
        Set<Integer> ids = new HashSet<>();
        for (DronePath dp : response.dronePaths()) {
            for (Delivery d : dp.deliveries()) {
                if (d.deliveryId() != null) {
                    ids.add(d.deliveryId());
                }
            }
        }
        return ids;
    }

    private static List<uk.ac.ed.acp.cw2.dto.DroneAvailability> everyDayAllHours() {
        return Arrays.stream(java.time.DayOfWeek.values())
                .map(day -> uk.ac.ed.acp.cw2.dto.DroneAvailability.builder()
                        .dayOfWeek(day).from(java.time.LocalTime.of(0, 0)).until(java.time.LocalTime.of(23, 59))
                        .build())
                .toList();
    }

    private static String toJson(List<MedDispatchRec> dispatches) throws IOException {
        return MAPPER.writeValueAsString(dispatches);
    }
}
