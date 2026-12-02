package uk.ac.ed.acp.cw2.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uk.ac.ed.acp.cw2.dto.Drone;
import uk.ac.ed.acp.cw2.dto.DroneAtServicePoint;
import uk.ac.ed.acp.cw2.dto.DronesForServicePoint;
import uk.ac.ed.acp.cw2.repository.IlpRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * R2-I11 from LO2 section 2.1.4: an early contract check against the real ILP service (whatever
 * ILP_ENDPOINT resolves to - the env var if set, otherwise IlpRestServiceConfig's hardcoded live
 * Azure default). Checks that real data maps onto this project's DTOs with every required field
 * populated. Tagged "contract" and excluded from the normal offline build via pom.xml's surefire
 * <excludedGroups> - run explicitly with: mvnw.cmd test -Dgroups=contract -Dtest=DroneContractR2Test
 */
@Tag("contract")
@SpringBootTest
public class DroneContractR2Test {

    @Autowired
    private IlpRepository ilpRepository;

    @Test
    @DisplayName("R2-I11: real ILP /drones data maps to Drone DTOs with no required field null")
    void realDrones_mapCompletely() {
        List<Drone> drones = ilpRepository.getAllDrones();

        assertFalse(drones.isEmpty(), "Expected at least one drone from the real ILP service");
        for (Drone drone : drones) {
            assertNotNull(drone.id(), "Drone id should not be null");
            assertNotNull(drone.capability(), "Drone capability should not be null for drone " + drone.id());
            assertNotNull(drone.capability().cooling(), "cooling should not be null for drone " + drone.id());
            assertNotNull(drone.capability().heating(), "heating should not be null for drone " + drone.id());
            assertNotNull(drone.capability().capacity(), "capacity should not be null for drone " + drone.id());
            assertNotNull(drone.capability().maxMoves(), "maxMoves should not be null for drone " + drone.id());
            assertNotNull(drone.capability().costPerMove(), "costPerMove should not be null for drone " + drone.id());
            assertNotNull(drone.capability().costInitial(), "costInitial should not be null for drone " + drone.id());
            assertNotNull(drone.capability().costFinal(), "costFinal should not be null for drone " + drone.id());
        }
    }

    @Test
    @DisplayName("R2-I11: real ILP /drones-for-service-points data maps to DTOs with no required field null")
    void realDronesForServicePoints_mapCompletely() {
        List<DronesForServicePoint> dronesForServicePoints = ilpRepository.getDronesForServicePoint();

        assertFalse(dronesForServicePoints.isEmpty(), "Expected at least one service point from the real ILP service");
        for (DronesForServicePoint dfsp : dronesForServicePoints) {
            assertNotNull(dfsp.servicePointId(), "servicePointId should not be null");
            assertNotNull(dfsp.drones(), "drones list should not be null for service point " + dfsp.servicePointId());
            for (DroneAtServicePoint droneAtSp : dfsp.drones()) {
                assertNotNull(droneAtSp.id(), "drone id should not be null at service point " + dfsp.servicePointId());
                assertNotNull(droneAtSp.availability(), "availability should not be null for drone " + droneAtSp.id());
            }
        }
    }
}
