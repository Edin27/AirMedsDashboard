package uk.ac.ed.acp.cw2.testsupport;

import uk.ac.ed.acp.cw2.dto.*;
import uk.ac.ed.acp.cw2.model.Capability;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Reusable fleet/area fixtures for R1-R3 tests. Copied in shape from the real ILP service
 * and then hand-edited to create the edge cases LO2 needs (e.g. a drone available
 * Mon 09:00-17:00 only, a drone with no cooling/heating, a drone with missing capability).
 */
public final class IlpFixtures {

    private IlpFixtures() {}

    public static final LngLat SERVICE_POINT_LOCATION = new LngLat(-3.192473, 55.946233);

    public static ServicePoint servicePoint() {
        return new ServicePoint("George Square", 1, SERVICE_POINT_LOCATION);
    }

    public static ServicePoint servicePoint(int id, LngLat location) {
        return new ServicePoint("SP-" + id, id, location);
    }

    public static DroneAvailability mondayNineToFive() {
        return DroneAvailability.builder()
                .dayOfWeek(DayOfWeek.MONDAY)
                .from(LocalTime.of(9, 0))
                .until(LocalTime.of(17, 0))
                .build();
    }

    public static Drone droneNoCoolingNoHeating(String id) {
        return Drone.builder()
                .id(id)
                .name("Drone-" + id)
                .capability(Capability.builder()
                        .cooling(false)
                        .heating(false)
                        .capacity(5.0)
                        .maxMoves(1000)
                        .costPerMove(1.0)
                        .costInitial(2.0)
                        .costFinal(2.0)
                        .build())
                .build();
    }

    public static Drone droneCoolingOnly(String id) {
        return Drone.builder()
                .id(id)
                .name("Drone-" + id)
                .capability(Capability.builder()
                        .cooling(true)
                        .heating(false)
                        .capacity(5.0)
                        .maxMoves(1000)
                        .costPerMove(1.0)
                        .costInitial(2.0)
                        .costFinal(2.0)
                        .build())
                .build();
    }

    public static Drone droneCoolingAndHeating(String id) {
        return Drone.builder()
                .id(id)
                .name("Drone-" + id)
                .capability(Capability.builder()
                        .cooling(true)
                        .heating(true)
                        .capacity(10.0)
                        .maxMoves(1000)
                        .costPerMove(1.0)
                        .costInitial(2.0)
                        .costFinal(2.0)
                        .build())
                .build();
    }

    public static Drone drone(String id, double capacity, boolean cooling, boolean heating,
                               int maxMoves, double costPerMove, double costInitial, double costFinal) {
        return Drone.builder()
                .id(id)
                .name("Drone-" + id)
                .capability(Capability.builder()
                        .cooling(cooling)
                        .heating(heating)
                        .capacity(capacity)
                        .maxMoves(maxMoves)
                        .costPerMove(costPerMove)
                        .costInitial(costInitial)
                        .costFinal(costFinal)
                        .build())
                .build();
    }

    /** A drone whose capability field is entirely missing (null) - simulates a malformed ILP response. */
    public static Drone droneWithMissingCapability(String id) {
        return Drone.builder()
                .id(id)
                .name("Drone-" + id)
                .capability(null)
                .build();
    }

    public static DroneAtServicePoint droneAtServicePoint(String droneId, List<DroneAvailability> availability) {
        return DroneAtServicePoint.builder()
                .id(droneId)
                .availability(availability)
                .build();
    }

    public static DronesForServicePoint dronesForServicePoint(int servicePointId, List<DroneAtServicePoint> drones) {
        return DronesForServicePoint.builder()
                .servicePointId(servicePointId)
                .drones(drones)
                .build();
    }

    /** A small fleet of 5 drones used across R2 category-partition tests. */
    public static final String DRONE_NO_TEMP = "D-NONE";
    public static final String DRONE_COOLING = "D-COOL";
    public static final String DRONE_BOTH = "D-BOTH";
    public static final String DRONE_SMALL_CAPACITY = "D-SMALL";
    public static final String DRONE_MONDAY_ONLY = "D-MON";

    public static List<Drone> standardFleet() {
        return List.of(
                droneNoCoolingNoHeating(DRONE_NO_TEMP),
                droneCoolingOnly(DRONE_COOLING),
                droneCoolingAndHeating(DRONE_BOTH),
                drone(DRONE_SMALL_CAPACITY, 3.0, false, false, 1000, 1.0, 2.0, 2.0),
                drone(DRONE_MONDAY_ONLY, 10.0, true, true, 1000, 1.0, 2.0, 2.0)
        );
    }

    public static List<DronesForServicePoint> standardDronesForServicePoints() {
        DroneAvailability allWeek = DroneAvailability.builder()
                .dayOfWeek(DayOfWeek.MONDAY).from(LocalTime.of(0, 0)).until(LocalTime.of(23, 59))
                .build();

        List<DroneAvailability> everyDay = List.of(
                availabilityFor(DayOfWeek.MONDAY), availabilityFor(DayOfWeek.TUESDAY),
                availabilityFor(DayOfWeek.WEDNESDAY), availabilityFor(DayOfWeek.THURSDAY),
                availabilityFor(DayOfWeek.FRIDAY), availabilityFor(DayOfWeek.SATURDAY),
                availabilityFor(DayOfWeek.SUNDAY)
        );

        List<DroneAtServicePoint> drones = List.of(
                droneAtServicePoint(DRONE_NO_TEMP, everyDay),
                droneAtServicePoint(DRONE_COOLING, everyDay),
                droneAtServicePoint(DRONE_BOTH, everyDay),
                droneAtServicePoint(DRONE_SMALL_CAPACITY, everyDay),
                droneAtServicePoint(DRONE_MONDAY_ONLY, List.of(mondayNineToFive()))
        );

        return List.of(dronesForServicePoint(1, drones));
    }

    private static DroneAvailability availabilityFor(DayOfWeek day) {
        return DroneAvailability.builder()
                .dayOfWeek(day).from(LocalTime.of(0, 0)).until(LocalTime.of(23, 59))
                .build();
    }

    public static List<ServicePoint> standardServicePoints() {
        return List.of(servicePoint());
    }

    public static MedDispatchRec dispatch(int id, LngLat delivery, double capacity, Boolean cooling, Boolean heating, Double maxCost) {
        return MedDispatchRec.builder()
                .id(id)
                .delivery(delivery)
                .requirements(DispatchRequirements.builder()
                        .capacity(capacity)
                        .cooling(cooling)
                        .heating(heating)
                        .maxCost(maxCost)
                        .build())
                .build();
    }

    public static MedDispatchRec dispatch(int id, LngLat delivery, double capacity, Boolean cooling, Boolean heating,
                                           Double maxCost, java.time.LocalDate date, LocalTime time) {
        return MedDispatchRec.builder()
                .id(id)
                .delivery(delivery)
                .date(date)
                .time(time)
                .requirements(DispatchRequirements.builder()
                        .capacity(capacity)
                        .cooling(cooling)
                        .heating(heating)
                        .maxCost(maxCost)
                        .build())
                .build();
    }

    public static RestrictedAreaRequest rectangle(String name, int id, double minLng, double minLat, double maxLng, double maxLat) {
        List<LngLat> vertices = List.of(
                new LngLat(minLng, minLat),
                new LngLat(minLng, maxLat),
                new LngLat(maxLng, maxLat),
                new LngLat(maxLng, minLat),
                new LngLat(minLng, minLat)
        );
        return RestrictedAreaRequest.builder().name(name).id(id).vertices(vertices).build();
    }

    /**
     * A U-shaped obstacle (opening faces east) built from 3 rectangles, centred so that a drone
     * travelling due east from (-3.1960, 55.9460) towards (-3.1900, 55.9460) must detour around it.
     */
    public static List<RestrictedAreaRequest> uShapedObstacle() {
        return List.of(
                rectangle("u-top", 101, -3.1950, 55.9465, -3.1920, 55.9475),
                rectangle("u-bottom", 102, -3.1950, 55.9445, -3.1920, 55.9455),
                rectangle("u-back", 103, -3.1950, 55.9445, -3.1940, 55.9475)
        );
    }
}
