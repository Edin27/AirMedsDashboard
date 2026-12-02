package uk.ac.ed.acp.cw2.service;

import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uk.ac.ed.acp.cw2.dto.Drone;
import uk.ac.ed.acp.cw2.dto.DroneAtServicePoint;
import uk.ac.ed.acp.cw2.dto.MedDispatchRec;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.repository.IlpRepository;
import uk.ac.ed.acp.cw2.testsupport.IlpFixtures;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * R2-I1..I8 from LO2 section 2.1.4: category-partition tests of DroneService.queryAvailableDrones
 * against a mocked IlpRepository (integration between DroneService's own filtering steps, no
 * Spring context needed). Categories: temperature need, drone temperature ability, total capacity
 * vs drone capacity, day of week, time of day, number of dispatches (AND rule).
 *
 * The service point location is deliberately close to the delivery points and every fixture drone
 * has a generous maxMoves/no maxCost on the dispatch, so the move/cost estimate step inside
 * queryAvailableDrones (fulfillMaxCostMoveDrones) never becomes the deciding factor - only the
 * category under test should decide inclusion/exclusion.
 */
public class DroneServiceR2Test {

    private final GeometricService geometricService = new GeometricService();

    private DroneService newServiceWith(List<Drone> drones, List<DroneAtServicePoint> dronesAtServicePoint) {
        IlpRepository repo = mock(IlpRepository.class);
        when(repo.getAllDrones()).thenReturn(drones);
        when(repo.getDronesForServicePoint())
                .thenReturn(List.of(IlpFixtures.dronesForServicePoint(1, dronesAtServicePoint)));
        when(repo.getServicePoints()).thenReturn(IlpFixtures.standardServicePoints());
        return new DroneService(repo, geometricService);
    }

    private static final LngLat NEARBY_DELIVERY = new LngLat(-3.192473, 55.946500);

    @Test
    @DisplayName("R2-I1: dispatch needs cooling, all drones have no cooling -> drone not returned")
    void coolingNeeded_noDroneHasCooling_excluded() {
        Drone noTemp = IlpFixtures.droneNoCoolingNoHeating("D1");
        DroneAtServicePoint dAtSp = IlpFixtures.droneAtServicePoint("D1", everyDayAllHours());

        DroneService service = newServiceWith(List.of(noTemp), List.of(dAtSp));
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, true, null, null);

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertTrue(result.isEmpty(), "No drone has cooling, so none should be returned");
    }

    @Test
    @DisplayName("R2-I2: dispatch needs heating and cooling, fleet has a drone with both -> drone returned")
    void heatingAndCoolingNeeded_droneWithBoth_included() {
        Drone both = IlpFixtures.droneCoolingAndHeating("D-BOTH");
        Drone coolingOnly = IlpFixtures.droneCoolingOnly("D-COOL");
        List<DroneAtServicePoint> atSp = List.of(
                IlpFixtures.droneAtServicePoint("D-BOTH", everyDayAllHours()),
                IlpFixtures.droneAtServicePoint("D-COOL", everyDayAllHours())
        );

        DroneService service = newServiceWith(List.of(both, coolingOnly), atSp);
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, true, true, null);

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertEquals(List.of("D-BOTH"), result, "Only the drone with both cooling and heating should match");
    }

    @Test
    @DisplayName("R2-I3: total capacity exactly equal to drone capacity -> drone returned (boundary allowed)")
    void capacityExactlyEqual_included() {
        Drone drone = IlpFixtures.drone("D1", 5.0, false, false, 1000, 1.0, 2.0, 2.0);
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", everyDayAllHours());

        DroneService service = newServiceWith(List.of(drone), List.of(atSp));
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 5.0, false, false, null);

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertEquals(List.of("D1"), result, "Capacity exactly equal to drone capacity must be accepted");
    }

    @Test
    @DisplayName("R2-I4: total capacity just above drone capacity -> drone not returned")
    void capacityJustAbove_excluded() {
        Drone drone = IlpFixtures.drone("D1", 5.0, false, false, 1000, 1.0, 2.0, 2.0);
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", everyDayAllHours());

        DroneService service = newServiceWith(List.of(drone), List.of(atSp));
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 5.0001, false, false, null);

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertTrue(result.isEmpty(), "Capacity just above drone capacity must be rejected");
    }

    @Test
    @DisplayName("R2-I5: drone available Monday 09:00-17:00, dispatch is on Tuesday -> drone not returned")
    void wrongDayOfWeek_excluded() {
        Drone drone = IlpFixtures.drone("D1", 10.0, false, false, 1000, 1.0, 2.0, 2.0);
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", List.of(IlpFixtures.mondayNineToFive()));

        DroneService service = newServiceWith(List.of(drone), List.of(atSp));
        LocalDate tuesday = LocalDate.of(2025, 1, 7);
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null, tuesday, LocalTime.of(10, 0));

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertTrue(result.isEmpty(), "Drone is only available Monday, dispatch is Tuesday, should be excluded");
    }

    @Test
    @DisplayName("R2-I6: same drone, dispatch Monday 17:00 exactly -> drone returned (window end is inclusive)")
    void exactlyAtWindowEnd_included() {
        Drone drone = IlpFixtures.drone("D1", 10.0, false, false, 1000, 1.0, 2.0, 2.0);
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", List.of(IlpFixtures.mondayNineToFive()));

        DroneService service = newServiceWith(List.of(drone), List.of(atSp));
        LocalDate monday = LocalDate.of(2025, 1, 6);
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null, monday, LocalTime.of(17, 0));

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertEquals(List.of("D1"), result, "The code includes both ends of the availability window");
    }

    @Test
    @DisplayName("R2-I7: two dispatches, drone suits one but not the other -> drone not returned (AND rule)")
    void twoDispatchesOneUnsuited_excluded() {
        Drone drone = IlpFixtures.drone("D1", 10.0, false, false, 1000, 1.0, 2.0, 2.0);
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", List.of(IlpFixtures.mondayNineToFive()));

        DroneService service = newServiceWith(List.of(drone), List.of(atSp));
        LocalDate monday = LocalDate.of(2025, 1, 6);
        LocalDate tuesday = LocalDate.of(2025, 1, 7);
        MedDispatchRec dispatchOnMonday = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null, monday, LocalTime.of(10, 0));
        MedDispatchRec dispatchOnTuesday = IlpFixtures.dispatch(2, NEARBY_DELIVERY, 1.0, false, false, null, tuesday, LocalTime.of(10, 0));

        List<String> result = service.queryAvailableDrones(List.of(dispatchOnMonday, dispatchOnTuesday));

        assertTrue(result.isEmpty(),
                "Drone fits dispatch 1 (Monday) but not dispatch 2 (Tuesday); the AND rule must exclude it entirely");
    }

    @Test
    @DisplayName("R2-I8: no dispatch needs cooling or heating -> any capacity/availability-matching drone is returned")
    void noTemperatureRequirement_anyMatchingDroneIncluded() {
        Drone noTemp = IlpFixtures.droneNoCoolingNoHeating("D1");
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", everyDayAllHours());

        DroneService service = newServiceWith(List.of(noTemp), List.of(atSp));
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null);

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertEquals(List.of("D1"), result, "A drone with no temperature control is fine when none is required");
    }

    // R2's category table (LO2 2.1.4) lists "outside" as a Time of day choice, alongside "inside
    // window", "exactly at start" and "exactly at end" - but only the exact-boundary case (R2-I6)
    // was ever implemented. These two close that gap, and also close a JaCoCo branch-coverage gap
    // on availableDroneForMedByDateTime's time-window check (both halves of the !isBefore &&
    // !isAfter condition previously only ever evaluated true).

    @Test
    @DisplayName("R2-I12: dispatch time before the drone's availability window starts -> drone not returned")
    void timeBeforeWindowStart_excluded() {
        Drone drone = IlpFixtures.drone("D1", 10.0, false, false, 1000, 1.0, 2.0, 2.0);
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", List.of(IlpFixtures.mondayNineToFive()));

        DroneService service = newServiceWith(List.of(drone), List.of(atSp));
        LocalDate monday = LocalDate.of(2025, 1, 6);
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null, monday, LocalTime.of(8, 0));

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertTrue(result.isEmpty(), "08:00 is before the 09:00 window start, so the drone must be excluded");
    }

    @Test
    @DisplayName("R2-I13: dispatch time after the drone's availability window ends -> drone not returned")
    void timeAfterWindowEnd_excluded() {
        Drone drone = IlpFixtures.drone("D1", 10.0, false, false, 1000, 1.0, 2.0, 2.0);
        DroneAtServicePoint atSp = IlpFixtures.droneAtServicePoint("D1", List.of(IlpFixtures.mondayNineToFive()));

        DroneService service = newServiceWith(List.of(drone), List.of(atSp));
        LocalDate monday = LocalDate.of(2025, 1, 6);
        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null, monday, LocalTime.of(18, 0));

        List<String> result = service.queryAvailableDrones(List.of(dispatch));

        assertTrue(result.isEmpty(), "18:00 is after the 17:00 window end, so the drone must be excluded");
    }

    // The six tests below call the filter methods directly rather than through
    // queryAvailableDrones. Each targets a defensive branch (an ID the earlier pipeline stage
    // already filtered out, or malformed ILP data) that the full pipeline can never actually reach
    // in these tests, because every ID that survives one stage necessarily exists for the next
    // (same mocked IlpRepository). Closes a JaCoCo branch-coverage gap on fulfillMaxCostMoveDrones,
    // fulfillCapacityDroneId and fulfillCoolHeatDroneId.

    @Test
    @DisplayName("R2-I14: fulfillMaxCostMoveDrones defensively skips a service point ID not in getServicePoints()")
    void fulfillMaxCostMoveDrones_unknownServicePoint_skipped() {
        IlpRepository repo = mock(IlpRepository.class);
        when(repo.getAllDrones()).thenReturn(List.of(IlpFixtures.drone("D1", 10.0, false, false, 1000, 1.0, 2.0, 2.0)));
        when(repo.getServicePoints()).thenReturn(IlpFixtures.standardServicePoints()); // only SP id 1 exists
        DroneService service = new DroneService(repo, geometricService);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null);
        List<Pair<Integer, List<String>>> input = List.of(Pair.of(999, List.of("D1"))); // SP 999 doesn't exist

        Set<String> result = service.fulfillMaxCostMoveDrones(List.of(dispatch), input);

        assertTrue(result.isEmpty(), "An unknown service point ID must be skipped, not crash");
    }

    @Test
    @DisplayName("R2-I15: fulfillMaxCostMoveDrones defensively skips a drone ID not in getAllDrones()")
    void fulfillMaxCostMoveDrones_unknownDrone_skipped() {
        IlpRepository repo = mock(IlpRepository.class);
        when(repo.getAllDrones()).thenReturn(List.of(IlpFixtures.drone("D1", 10.0, false, false, 1000, 1.0, 2.0, 2.0)));
        when(repo.getServicePoints()).thenReturn(IlpFixtures.standardServicePoints()); // SP id 1 exists
        DroneService service = new DroneService(repo, geometricService);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null);
        List<Pair<Integer, List<String>>> input = List.of(Pair.of(1, List.of("GHOST"))); // drone doesn't exist

        Set<String> result = service.fulfillMaxCostMoveDrones(List.of(dispatch), input);

        assertTrue(result.isEmpty(), "An unknown drone ID must be skipped, not crash");
    }

    @Test
    @DisplayName("R2-I16: fulfillCapacityDroneId defensively excludes a drone ID not in getAllDrones()")
    void fulfillCapacityDroneId_unknownDrone_excluded() {
        IlpRepository repo = mock(IlpRepository.class);
        when(repo.getAllDrones()).thenReturn(List.of());
        DroneService service = new DroneService(repo, geometricService);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null);

        Set<String> result = service.fulfillCapacityDroneId(List.of(dispatch), Set.of("GHOST"));

        assertTrue(result.isEmpty(), "A drone ID with no matching details must be excluded, not crash");
    }

    @Test
    @DisplayName("R2-I17: fulfillCapacityDroneId defensively excludes a drone that exists but has missing capability data")
    void fulfillCapacityDroneId_missingCapability_excluded() {
        IlpRepository repo = mock(IlpRepository.class);
        when(repo.getAllDrones()).thenReturn(List.of(IlpFixtures.droneWithMissingCapability("D1")));
        DroneService service = new DroneService(repo, geometricService);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null);

        Set<String> result = service.fulfillCapacityDroneId(List.of(dispatch), Set.of("D1"));

        assertTrue(result.isEmpty(), "A drone that exists but has no capability data must be excluded, not crash");
    }

    @Test
    @DisplayName("R2-I18: fulfillCoolHeatDroneId defensively excludes a drone with missing capability data")
    void fulfillCoolHeatDroneId_missingCapability_excluded() {
        IlpRepository repo = mock(IlpRepository.class);
        when(repo.getAllDrones()).thenReturn(List.of(IlpFixtures.droneWithMissingCapability("D1")));
        DroneService service = new DroneService(repo, geometricService);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null);

        Set<String> result = service.fulfillCoolHeatDroneId(List.of(dispatch), Set.of("D1"));

        assertTrue(result.isEmpty(), "A drone with missing capability data must be excluded, not crash");
    }

    @Test
    @DisplayName("R2-I19: fulfillCoolHeatDroneId defensively excludes a drone ID not in getAllDrones()")
    void fulfillCoolHeatDroneId_unknownDrone_excluded() {
        IlpRepository repo = mock(IlpRepository.class);
        when(repo.getAllDrones()).thenReturn(List.of());
        DroneService service = new DroneService(repo, geometricService);

        MedDispatchRec dispatch = IlpFixtures.dispatch(1, NEARBY_DELIVERY, 1.0, false, false, null);

        Set<String> result = service.fulfillCoolHeatDroneId(List.of(dispatch), Set.of("GHOST"));

        assertTrue(result.isEmpty(), "An unknown drone ID must be excluded, not crash");
    }

    /** Every day of the week, 00:00-23:59, so date/time is never the deciding factor. */
    private static List<uk.ac.ed.acp.cw2.dto.DroneAvailability> everyDayAllHours() {
        return java.util.Arrays.stream(java.time.DayOfWeek.values())
                .map(day -> uk.ac.ed.acp.cw2.dto.DroneAvailability.builder()
                        .dayOfWeek(day).from(LocalTime.of(0, 0)).until(LocalTime.of(23, 59))
                        .build())
                .toList();
    }
}
