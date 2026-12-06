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
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repository layer for fetching data from the ILP REST service.
 * Handles all external API calls to get drone and service point data.
 */
@Slf4j
@Repository
public class IlpRepository {
    private final String ilpEndPoint;
    private final RestTemplate restTemplate;

    // Running count of failed ILP calls across all endpoints, and total time spent waiting on
    // the ILP service - lets callers tell "service down" (count > 0) apart from "legitimately no
    // data" (count == 0, empty list), and lets calcDeliveryPath report ILP wait time per request.
    private final AtomicLong failureCount = new AtomicLong();
    private final AtomicLong totalWaitNanos = new AtomicLong();

    @Autowired
    public IlpRepository(String ilpEndPoint, RestTemplate restTemplate) {
        this.ilpEndPoint = ilpEndPoint;
        this.restTemplate = restTemplate;
    }

    public long getFailureCount() {
        return failureCount.get();
    }

    public long getTotalWaitNanos() {
        return totalWaitNanos.get();
    }

    public List<Drone> getAllDrones() {
        String url = ilpEndPoint + "/drones";
        long start = System.nanoTime();
        try {
            log.info("Fetching drones info from : {}", url);

            Drone[] drones = restTemplate.getForObject(url, Drone[].class);

            if (drones == null) {
                log.warn("No drones found");
                return List.of();
            }

            log.info("Successfully fetched {} drones", drones.length);
            return Arrays.asList(drones);

        } catch (RestClientException e) {
            failureCount.incrementAndGet();
            log.warn("Error fetching drones info from : {}", ilpEndPoint, e);
            return List.of();
        } finally {
            totalWaitNanos.addAndGet(System.nanoTime() - start);
        }
    }

    public List<DronesForServicePoint> getDronesForServicePoint() {
        String url = ilpEndPoint + "/drones-for-service-points";
        long start = System.nanoTime();
        try {
            log.info("Fetching drones for service points from : {}", url);

            DronesForServicePoint[] dronesForServicePoints = restTemplate.getForObject(url, DronesForServicePoint[].class);

            if (dronesForServicePoints == null) {
                log.warn("No drones for service points found");
                return List.of();
            }
            log.info("Successfully fetched drones for service points");
            return Arrays.asList(dronesForServicePoints);

        } catch (RestClientException e) {
            failureCount.incrementAndGet();
            log.warn("Error fetching drones for service points from : {}", ilpEndPoint, e);
            return List.of();
        } finally {
            totalWaitNanos.addAndGet(System.nanoTime() - start);
        }
    }

    public List<ServicePoint> getServicePoints() {
        String url = ilpEndPoint + "/service-points";
        long start = System.nanoTime();
        try {
            log.info("Fetching service points from : {}", url);

            ServicePoint[] servicePoints = restTemplate.getForObject(url, ServicePoint[].class);

            if (servicePoints == null) {
                log.warn("No service point found");
                return List.of();
            }
            log.info("Successfully fetched service points");
            return Arrays.asList(servicePoints);

        } catch (RestClientException e) {
            failureCount.incrementAndGet();
            log.warn("Error fetching service points from : {}", ilpEndPoint, e);
            return List.of();
        } finally {
            totalWaitNanos.addAndGet(System.nanoTime() - start);
        }
    }

    public List<RestrictedAreaRequest> getRestrictedAreas() {
        String url = ilpEndPoint + "/restricted-areas";
        long start = System.nanoTime();
        try {
            log.info("Fetching restricted areas from : {}", url);

            RestrictedAreaRequest[] restrictedAreas = restTemplate.getForObject(url, RestrictedAreaRequest[].class);

            if (restrictedAreas == null) {
                failureCount.incrementAndGet();
                log.warn("No restricted area found");
                return List.of();
            }
            log.info("Successfully fetched restricted areas");
            return Arrays.asList(restrictedAreas);

        } catch (RestClientException e) {
            failureCount.incrementAndGet();
            log.warn("Error fetching restricted areas from : {}", ilpEndPoint, e);
            return List.of();
        } finally {
            totalWaitNanos.addAndGet(System.nanoTime() - start);
        }
    }
}
