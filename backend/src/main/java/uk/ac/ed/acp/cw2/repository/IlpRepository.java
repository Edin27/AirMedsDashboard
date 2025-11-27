package uk.ac.ed.acp.cw2.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import uk.ac.ed.acp.cw2.dto.Drone;
import uk.ac.ed.acp.cw2.dto.DronesForServicePoint;
import uk.ac.ed.acp.cw2.dto.RestrictedAreaRequest;
import uk.ac.ed.acp.cw2.dto.ServicePoint;

import java.util.Arrays;
import java.util.List;

/**
 * Repository layer for fetching data from the ILP REST service.
 * Handles all external API calls to get drone and service point data.
 */
@Slf4j
@Repository
public class IlpRepository {
    private final String ilpEndPoint;
    private final RestTemplate restTemplate;

    @Autowired
    public IlpRepository(String ilpEndPoint, RestTemplate restTemplate) {
        this.ilpEndPoint = ilpEndPoint;
        this.restTemplate = restTemplate;
    }

    public List<Drone> getAllDrones() {
        try {
            String url = ilpEndPoint + "/drones";
            log.info("Fetching drones info from : {}", url);

            Drone[] drones = restTemplate.getForObject(url, Drone[].class);

            if (drones == null) {
                log.warn("No drones found");
                return List.of();
            }

            log.info("Successfully fetched {} drones", drones.length);
            return Arrays.asList(drones);

        } catch (RestClientException e) {
            log.warn("Error fetching drones info from : {}", ilpEndPoint, e);
            return List.of();
        }
    }

    public List<DronesForServicePoint> getDronesForServicePoint() {
        try {
            String url = ilpEndPoint + "/drones-for-service-points";
            log.info("Fetching drones for service points from : {}", url);

            DronesForServicePoint[] dronesForServicePoints = restTemplate.getForObject(url, DronesForServicePoint[].class);

            if (dronesForServicePoints == null) {
                log.warn("No drones for service points found");
                return List.of();
            }
            log.info("Successfully fetched drones for service points");
            return Arrays.asList(dronesForServicePoints);

        } catch (RestClientException e) {
            log.warn("Error fetching drones for service points from : {}", ilpEndPoint, e);
            return List.of();
        }
    }

    public List<ServicePoint> getServicePoints() {
        try {
            String url = ilpEndPoint + "/service-points";
            log.info("Fetching service points from : {}", url);

            ServicePoint[] servicePoints = restTemplate.getForObject(url, ServicePoint[].class);

            if (servicePoints == null) {
                log.warn("No service point found");
                return List.of();
            }
            log.info("Successfully fetched service points");
            return Arrays.asList(servicePoints);

        } catch (RestClientException e) {
            log.warn("Error fetching service points from : {}", ilpEndPoint, e);
            return List.of();
        }
    }

    public List<RestrictedAreaRequest> getRestrictedAreas() {
        try {
            String url = ilpEndPoint + "/restricted-areas";
            log.info("Fetching restricted areas from : {}", url);

            RestrictedAreaRequest[] restrictedAreas = restTemplate.getForObject(url, RestrictedAreaRequest[].class);

            if (restrictedAreas == null) {
                log.warn("No restricted area found");
                return List.of();
            }
            log.info("Successfully fetched restricted areas");
            return Arrays.asList(restrictedAreas);

        } catch (RestClientException e) {
            log.warn("Error fetching restricted areas from : {}", ilpEndPoint, e);
            return List.of();
        }
    }
}
