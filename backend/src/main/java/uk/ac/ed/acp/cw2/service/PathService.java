package uk.ac.ed.acp.cw2.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ed.acp.cw2.data.DroneAssignment;
import uk.ac.ed.acp.cw2.dto.*;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.model.Region;
import uk.ac.ed.acp.cw2.repository.IlpRepository;

import java.time.LocalDate;
import java.util.*;

import static java.lang.Math.abs;
import static java.lang.Math.ceil;

@Slf4j
@Service
public class PathService {
    public static final double STEP = 0.00015;
    public static final double TOLERANCE = 1e-12;

    private final IlpRepository ilpRepository;
    private final GeometricService geometricService;
    private final DroneService droneService;

    @Autowired
    PathService(IlpRepository ilpRepository, GeometricService geometricService, DroneService droneService) {
        this.ilpRepository = ilpRepository;
        this.geometricService = geometricService;
        this.droneService = droneService;
    }

    private static class ServicePointWithDrone {
        ServicePoint servicePoint;
        DroneAtServicePoint droneAtServicePoint;

        ServicePointWithDrone(ServicePoint sp, DroneAtServicePoint drone) {
            this.servicePoint = sp;
            this.droneAtServicePoint = drone;
        }
    }

    // Add this helper method
    private List<ServicePointWithDrone> findServicePointsWithDrone(String droneId, MedDispatchRec medDispatchRec) {
        List<ServicePointWithDrone> result = new ArrayList<>();
        List<DronesForServicePoint> dronesForServicePoints = ilpRepository.getDronesForServicePoint();

        for(DronesForServicePoint dronesForSP : dronesForServicePoints){
            ServicePoint servicePoint = findSPById(dronesForSP.servicePointId());
            if(servicePoint == null){
                continue;
            }

            // Find if this service point has the drone
            DroneAtServicePoint droneAtSP = findDroneAtServicePoint(dronesForSP, droneId);
            if(droneAtSP != null){
                // Check if drone is available at the right time
                if(droneService.availableDroneForMedByDateTime(
                        Collections.singletonList(medDispatchRec), droneAtSP) != null){
                    result.add(new ServicePointWithDrone(servicePoint, droneAtSP));
                }
            }
        }

        return result;
    }


    public Map<LocalDate, List<MedDispatchRec>> groupByDate(List<MedDispatchRec> medDispatchRecs) {
        Map<LocalDate, List<MedDispatchRec>> grouped = new HashMap<>();
        for(MedDispatchRec medDispatchRec : medDispatchRecs){
            LocalDate date = medDispatchRec.date();
            grouped.computeIfAbsent(date, k -> new ArrayList<>()).add(medDispatchRec);
        }
        return grouped;
    }

    public ServicePoint findSPById(Integer id) {
        List<ServicePoint> servicePoints = ilpRepository.getServicePoints();
        return servicePoints.stream()
                .filter(sp -> sp.id().equals(id))
                .findFirst()
                .orElse(null);
    }

    public DroneAtServicePoint findDroneAtServicePoint(DronesForServicePoint droneForSP, String droneId) {
        return droneForSP.drones().stream()
                .filter(droneAtSP -> droneAtSP.id().equals(droneId))
                .findFirst()
                .orElse(null);
    }


    public boolean canDroneHandleDeliveriesQuick(
            Drone drone,
            DroneAtServicePoint droneAtSP,
            ServicePoint servicePoint,
            List<MedDispatchRec> medDispatchRecs
    ){
        // Check date and time availability
        if(droneService.availableDroneForMedByDateTime(medDispatchRecs, droneAtSP) == null){
            return false;
        }

        // Check capacity
        double totalCapacity = medDispatchRecs.stream()
                .mapToDouble(rec -> rec.requirements().capacity())
                .sum();
        if(totalCapacity > drone.capability().capacity()){
            return false;
        }

        // Check cooling and heating requirements
        boolean reqCooling = medDispatchRecs.stream()
                .anyMatch(rec -> Boolean.TRUE.equals(rec.requirements().cooling()));

        boolean reqHeating = medDispatchRecs.stream()
                .anyMatch(rec -> Boolean.TRUE.equals(rec.requirements().heating()));

        boolean droneHasCooling = Boolean.TRUE.equals(drone.capability().cooling());
        boolean droneHasHeating = Boolean.TRUE.equals(drone.capability().heating());

        if((reqCooling && !droneHasCooling) || (reqHeating && !droneHasHeating)){
            return false;
        }

        //Use generous heuristic estimate instead of actual pathfinding
        List<LngLat> deliveryLocations = medDispatchRecs.stream()
                .map(MedDispatchRec::delivery)
                .toList();

        LngLat servicePtLngLat = new LngLat(servicePoint.location().lng(), servicePoint.location().lat());

        double totalDistance = droneService.totalDistance(servicePtLngLat, deliveryLocations);

        // Add buffer because assume path might be longer due to obstacles
        int estimatedMoves = (int) ceil((totalDistance / STEP)* 1.5) + medDispatchRecs.size();

        if(estimatedMoves > drone.capability().maxMoves()){
            return false;
        }

        return true;
    }

    // Greedy algorithm selection without repeated path validation
    public List<MedDispatchRec> findLargestFeasibleSetFast(
            Drone drone, DroneAtServicePoint droneAvailability,
            ServicePoint servicePoint, List<MedDispatchRec> medDispatchRecs
    ){
        List<MedDispatchRec> selected = new ArrayList<>();
        List<MedDispatchRec> candidates = new ArrayList<>(medDispatchRecs);

        // Sort by distance from service point
        LngLat spPos = new LngLat(servicePoint.location().lng(), servicePoint.location().lat());
        candidates.sort((a, b) -> Double.compare(
                calcDistance(spPos, a.delivery()),
                calcDistance(spPos, b.delivery())
        ));

        // Add deliveries greedily with only estimation checks
        for(MedDispatchRec delivery : candidates){
            List<MedDispatchRec> test = new ArrayList<>(selected);
            test.add(delivery);

            // Only use quick and estimated validation
            if(canDroneHandleDeliveriesQuick(drone, droneAvailability, servicePoint, test)){
                selected.add(delivery);
            }
        }
        return selected;
    }

    // Faster assignment finding
    public DroneAssignment findBestAssignmentFast(List<MedDispatchRec> remainingDeliveries){
        List<DronesForServicePoint> dronesForServicePoints = ilpRepository.getDronesForServicePoint();

        DroneAssignment bestAssignment = null;
        int maxDeliveriesHandled = 0;

        for(DronesForServicePoint dronesForSP : dronesForServicePoints){
            ServicePoint servicePoint = findSPById(dronesForSP.servicePointId());
            if(servicePoint == null){
                log.warn("ServicePoint with id {} not found", dronesForSP.servicePointId());
                continue;
            }

            for(DroneAtServicePoint droneAtSP : dronesForSP.drones()){
                String droneId = droneAtSP.id();
                Drone drone = droneService.droneDetailsById(droneId).orElse(null);
                if (drone == null){
                    log.warn("Drone with id {} not found", droneId);
                    continue;
                }

                // Use fast feasibility check
                List<MedDispatchRec> feasibleSet = findLargestFeasibleSetFast(
                        drone,
                        droneAtSP,
                        servicePoint,
                        remainingDeliveries
                );

                if(feasibleSet.size() > maxDeliveriesHandled){
                    maxDeliveriesHandled = feasibleSet.size();
                    bestAssignment = new DroneAssignment(drone, servicePoint, feasibleSet);
                }
            }
        }
        return bestAssignment;
    }

    public List<DroneAssignment> assignDeliveriesToDronesFast(List<MedDispatchRec> deliveries){
        List<DroneAssignment> assignments = new ArrayList<>();
        List<MedDispatchRec> remainingDeliveries = new ArrayList<>(deliveries);

        while(!remainingDeliveries.isEmpty()){
            DroneAssignment bestAssignment = findBestAssignmentFast(remainingDeliveries);
            if(bestAssignment == null || bestAssignment.getMedDispatchRecs().isEmpty()){
                log.error("Cannot assign remaining deliveries with ids: {}"
                        , remainingDeliveries.stream().map(MedDispatchRec::id).toList());
                break;
            }
            assignments.add(bestAssignment);
            remainingDeliveries.removeAll(bestAssignment.getMedDispatchRecs());

            log.info("Assigned {} deliveries to drone {} at service point {}. Remaining: {}",
                    bestAssignment.getMedDispatchRecs().size(),
                    bestAssignment.getDrone().id(),
                    bestAssignment.getServicePoint().id(),
                    remainingDeliveries.size());
        }

        return assignments;
    }


    public double calcDistance(LngLat from, LngLat to){
        return geometricService.distanceTo(new LngLatPairRequest(from, to));
    }

    public boolean isValidMove(LngLat from, LngLat to, List<RestrictedAreaRequest> restrictedAreas){
        for(RestrictedAreaRequest restrictedArea: restrictedAreas){
            String name = restrictedArea.name();
            List<LngLat> vertices =  restrictedArea.vertices();
            Region region = new Region(name, vertices);

            if (geometricService.isInRegion(new IsInRegionRequest(to, region))){
                return false;
            }

            if(lineSegmentCrossesRegion(from, to, vertices)){
                return false;
            }
        }
        return true;
    }

    public boolean lineSegmentCrossesRegion(LngLat from, LngLat to, List<LngLat> vertices) {
        int n = vertices.size();
        for(int i = 0; i < n; i++){
            LngLat v1 = vertices.get(i);
            LngLat v2 = vertices.get((i + 1) % n);
            if(lineIntersect(from, to, v1, v2)){
                return true;
            }
        }
        return false;
    }

    public boolean lineIntersect(LngLat from, LngLat to, LngLat v1, LngLat v2){
        double orient1 = orientation(v1, from, to);
        double orient2 = orientation(v2, from, to);
        double orient3 = orientation(from, v1, v2);
        double orient4 = orientation(to, v1, v2);

        if(((orient1 > 0 && orient2 < 0) || (orient1 < 0 && orient2 > 0)) &&
                ((orient3 > 0 && orient4 < 0) || (orient3 < 0 && orient4 > 0))) {
            return true;
        }

        if(abs(orient1) < TOLERANCE && geometricService.isOnBorder(v1, from, to)) {return true;}
        if(abs(orient2) < TOLERANCE && geometricService.isOnBorder(v2, from, to)) {return true;}
        if(abs(orient3) < TOLERANCE && geometricService.isOnBorder(from, v1, v2)) {return true;}
        if(abs(orient4) < TOLERANCE && geometricService.isOnBorder(to, v1, v2)) {return true;}

        return false;
    }

    public double orientation(LngLat pt, LngLat linePt1, LngLat linePt2){
        return (((linePt2.lat() - linePt1.lat()) * (pt.lng() - linePt1.lng())) -
                ((linePt2.lng() - linePt1.lng()) * (pt.lat() - linePt1.lat())));
    }

    // Fast greedy pathfinding: always move toward goal, use simple obstacle avoidance
    public List<LngLat> findGreedyPath(LngLat start, LngLat destination, List<RestrictedAreaRequest> restrictedAreas){
        List<LngLat> path = new ArrayList<>();
        path.add(start);

        LngLat current = start;
        Set<String> visited = new HashSet<>();
        // Safety limit. Any reachable destination within the service area needs at most a
        // few thousand moves even with heavy obstacle detours, so this is still a very
        // generous ceiling - it exists to bound how long a genuinely unreachable destination
        // can spin for (risk K5), not to cap legitimate long paths.
        int maxIterations = 50000;
        int iterations = 0;
        boolean warnedNearLimit = false;

        while(!geometricService.isCloseTo(new LngLatPairRequest(current, destination)) && iterations < maxIterations){
            iterations++;

            if (!warnedNearLimit && iterations >= (int) (maxIterations * 0.8)) {
                log.warn("Pathfinding from {} to {} at {} iterations - over 80% of the {} limit",
                        start, destination, iterations, maxIterations);
                warnedNearLimit = true;
            }

            String currentKey = positionKey(current);
            visited.add(currentKey);

            // Get all 16 directions
            double[] angles = {0, 22.5, 45, 67.5, 90, 112.5, 135, 157.5, 180, 202.5, 225, 247.5, 270, 292.5, 315, 337.5};

            LngLat bestNext = null;
            double bestDistance = Double.MAX_VALUE;

            // Find the direction that brings us closest to the goal
            for (double angle : angles) {
                LngLat candidate = geometricService.nextPosition(new NextPositionRequest(current, angle));

                // Skip if invalid move
                if (!isValidMove(current, candidate, restrictedAreas)){
                    continue;
                }

                // Skip if visited recently
                String candidateKey = positionKey(candidate);
                if (visited.contains(candidateKey)){
                    continue;
                }

                double distToGoal = calcDistance(candidate, destination);
                if (distToGoal < bestDistance){
                    bestDistance = distToGoal;
                    bestNext = candidate;
                }
            }

            // try any valid move even if visited if stuck
            if (bestNext == null){
                for (double angle : angles) {
                    LngLat candidate = geometricService.nextPosition(new NextPositionRequest(current, angle));
                    if (isValidMove(current, candidate, restrictedAreas)){
                        bestNext = candidate;
                        break;
                    }
                }
            }

            // Clear some visited positions and try again if still stuck
            if (bestNext == null && visited.size() > 100){
                visited.clear();
                continue;
            }

            if (bestNext == null){
                log.warn("No path found from {} to {}", start, destination);
                log.info("Pathfinding search ended after {} iterations", iterations);
                return new ArrayList<>();
            }

            current = bestNext;
            path.add(current);
        }

        if (iterations >= maxIterations){
            log.warn("Pathfinding exceeded max iterations");
            log.info("Pathfinding search ended after {} iterations", iterations);
            return new ArrayList<>();
        }

        log.info("Pathfinding search ended after {} iterations", iterations);
        return path;
    }

    private String positionKey(LngLat pos){
        return String.format("%.6f,%.6f", pos.lng(), pos.lat());
    }

    public String getPathKey(LngLat from, LngLat to){
        return String.format("%.6f,%.6f->%.6f,%.6f",
                from.lng(), from.lat(), to.lng(), to.lat());
    }

    public List<LngLat> findGreedyPathCached(LngLat start, LngLat destination){
        long failuresBefore = ilpRepository.getFailureCount();
        List<RestrictedAreaRequest> restrictedAreas = ilpRepository.getRestrictedAreas();

        // Fail safe (FR10): if the no-fly zones could not be loaded, refuse to plan
        // rather than plan as if there were no zones. An empty path makes
        // calcCompletePathFast reject the trip, so the response is still HTTP 200 (FR16).
        if (ilpRepository.getFailureCount() > failuresBefore) {
            log.error("No-fly zones could not be loaded, refusing to plan {} -> {}", start, destination);
            return new ArrayList<>();
        }
        return findGreedyPath(start, destination, restrictedAreas);
    }

    // Calculate path with validation
    private DroneAssignment calcCompletePathFast(DroneAssignment assignment){
        Drone drone = assignment.getDrone();
        ServicePoint servicePoint = assignment.getServicePoint();
        List<MedDispatchRec> deliveries = assignment.getMedDispatchRecs();

        LngLat servicePointPos = new LngLat(
                servicePoint.location().lng(),
                servicePoint.location().lat()
        );

        List<MedDispatchRec> orderedDeliveries = orderDelivery(servicePointPos, deliveries);

        Map<String, List<LngLat>> calculatedPaths = new HashMap<>();
        LngLat currentPos = servicePointPos;
        int totalMoves = 0;

        // Calculate paths to each delivery
        for(MedDispatchRec delivery: orderedDeliveries){
            LngLat deliveryPos = delivery.delivery();

            String pathKey = getPathKey(currentPos, deliveryPos);
            List<LngLat> pathSegment = findGreedyPathCached(currentPos, deliveryPos);
            calculatedPaths.put(pathKey, pathSegment);

            if(pathSegment.isEmpty()){
                log.error("No path found from {} to {}", currentPos, deliveryPos);
                return null;
            }

            totalMoves += pathSegment.size() - 1;
            totalMoves += 1; // Hover
            currentPos = pathSegment.get(pathSegment.size() - 1);
        }

        // Return to service point
        String returnKey = getPathKey(currentPos, servicePointPos);
        List<LngLat> returnPath = findGreedyPathCached(currentPos, servicePointPos);
        calculatedPaths.put(returnKey, returnPath);

        if(returnPath.isEmpty()){
            log.error("No return path found from {} to {}", currentPos, servicePointPos);
            return null;
        }

        totalMoves += returnPath.size() - 1;

        // Validate constraints total cost, total move
        double totalCost = (totalMoves * drone.capability().costPerMove()) +
                drone.capability().costInitial() +
                drone.capability().costFinal();

        if(totalMoves > drone.capability().maxMoves()){
            log.warn("Total moves {} exceed drone maxMoves {}", totalMoves, drone.capability().maxMoves());
            return null;
        }

        // Check cost per delivery
        double costPerDelivery = totalCost / deliveries.size();
        for(MedDispatchRec delivery: deliveries){
            Double maxCost = delivery.requirements().maxCost();
            if(maxCost != null && costPerDelivery > maxCost){
                log.warn("Cost per delivery {} exceeds max cost {} for delivery {}",
                        costPerDelivery, maxCost, delivery.id());
                return null;
            }
        }

        assignment.setTotalMoves(totalMoves);
        assignment.setTotalCost(totalCost);
        assignment.setCalculatedPaths(calculatedPaths);

        return assignment;
    }

    public List<MedDispatchRec> orderDelivery(LngLat startPos, List<MedDispatchRec> deliveries){
        List<MedDispatchRec> ordered = new ArrayList<>();
        Set<MedDispatchRec> unvisited = new HashSet<>(deliveries);
        LngLat currentPos = startPos;

        while(!unvisited.isEmpty()){
            MedDispatchRec nearest = null;
            double minDistance = Double.MAX_VALUE;

            for(MedDispatchRec medDispatchRec: unvisited){
                LngLat deliveryPos = medDispatchRec.delivery();
                double heuristicsDistance = calcDistance(currentPos, deliveryPos);
                if(heuristicsDistance < minDistance){
                    minDistance = heuristicsDistance;
                    nearest = medDispatchRec;
                }
            }

            ordered.add(nearest);
            unvisited.remove(nearest);
            currentPos = nearest.delivery();
        }
        return ordered;
    }

    public DronePath convertToDronePath(DroneAssignment assignment){
        Drone drone = assignment.getDrone();
        ServicePoint servicePoint = assignment.getServicePoint();
        List<MedDispatchRec> deliveries = assignment.getMedDispatchRecs();
        Map<String, List<LngLat>> storedPaths = assignment.getCalculatedPaths();

        LngLat servicePointPos = new LngLat(
                servicePoint.location().lng(),
                servicePoint.location().lat()
        );

        List<MedDispatchRec> orderedDeliveries = orderDelivery(servicePointPos, deliveries);

        List<Delivery> deliveryDTOs = new ArrayList<>();
        LngLat currentPos = servicePointPos;

        for(MedDispatchRec medDispatch : orderedDeliveries){
            LngLat deliveryPos = medDispatch.delivery();

            String pathKey = getPathKey(currentPos, deliveryPos);
            List<LngLat> pathSegment;

            if(storedPaths != null && storedPaths.containsKey(pathKey)){
                pathSegment = storedPaths.get(pathKey);
            }else{
                pathSegment = findGreedyPathCached(currentPos, deliveryPos);
            }

            List<LngLat> flightPath = new ArrayList<>(pathSegment);
            currentPos = pathSegment.get(pathSegment.size() - 1);

            // Add hover
            flightPath.add(currentPos);

            Delivery deliveryDTO = new Delivery(medDispatch.id(), flightPath);
            deliveryDTOs.add(deliveryDTO);
        }

        // Return path
        String returnKey = getPathKey(currentPos, servicePointPos);
        List<LngLat> returnPath;

        if(storedPaths != null && storedPaths.containsKey(returnKey)){
            returnPath = storedPaths.get(returnKey);
        }else{
            returnPath = findGreedyPathCached(currentPos, servicePointPos);
        }

        Delivery returnDelivery = new Delivery(null, returnPath);
        deliveryDTOs.add(returnDelivery);

        return new DronePath(drone.id(), deliveryDTOs);
    }

    private record IndividualDeliveryOutcome(boolean handled, DronePath dronePath, double cost, int moves) {
        static IndividualDeliveryOutcome notHandled() {
            return new IndividualDeliveryOutcome(false, null, 0.0, 0);
        }
    }

    // Retries a single dispatch on its own, across every compatible drone/service point,
    // using the real path calculation. Used both for dispatches a grouped trip couldn't
    // fit and for dispatches the fast heuristic rejected before a trip ever formed.
    private IndividualDeliveryOutcome attemptIndividualDelivery(MedDispatchRec medDispatchRec) {
        List<MedDispatchRec> singleDeliveryList = Collections.singletonList(medDispatchRec);
        List<String> compatibleDrones = droneService.queryAvailableDrones(singleDeliveryList);

        if (compatibleDrones.isEmpty()) {
            log.error("No compatible drones found for delivery ID: {}", medDispatchRec.id());
            return IndividualDeliveryOutcome.notHandled();
        }

        for (String droneId : compatibleDrones) {
            // Find all service points that have this drone
            List<ServicePointWithDrone> servicePointsForDrone = findServicePointsWithDrone(droneId, medDispatchRec);

            if (servicePointsForDrone.isEmpty()) {
                log.warn("No service points found for drone ID: {}", droneId);
                continue;
            }

            // Sort service points by distance from delivery location
            LngLat deliveryLocation = medDispatchRec.delivery();
            servicePointsForDrone.sort((sp1, sp2) -> {
                double dist1 = calcDistance(
                        new LngLat(sp1.servicePoint.location().lng(), sp1.servicePoint.location().lat()),
                        deliveryLocation
                );
                double dist2 = calcDistance(
                        new LngLat(sp2.servicePoint.location().lng(), sp2.servicePoint.location().lat()),
                        deliveryLocation
                );
                return Double.compare(dist1, dist2);
            });

            // Try each service point with this drone
            for (ServicePointWithDrone spWithDrone : servicePointsForDrone) {
                ServicePoint servicePoint = spWithDrone.servicePoint;

                // Get drone details
                Optional<Drone> droneOpt = droneService.droneDetailsById(droneId);
                if (!droneOpt.isPresent()) {
                    log.warn("Drone details not found for ID: {}", droneId);
                    continue;
                }
                Drone drone = droneOpt.get();

                log.info("Trying delivery {} with drone {} from service point {}",
                        medDispatchRec.id(), droneId, servicePoint.id());

                // Create assignment and try actual path calculation
                DroneAssignment singleDeliveryAssignment = new DroneAssignment(
                        drone,
                        servicePoint,
                        singleDeliveryList
                );

                DroneAssignment completeAssignment = calcCompletePathFast(singleDeliveryAssignment);

                if (completeAssignment != null) {
                    log.info("Successfully handled delivery {} with drone {} from service point {}",
                            medDispatchRec.id(), droneId, servicePoint.id());
                    return new IndividualDeliveryOutcome(
                            true,
                            convertToDronePath(completeAssignment),
                            completeAssignment.getTotalCost(),
                            (int) ceil(completeAssignment.getTotalMoves())
                    );
                } else {
                    log.warn("Failed to create path for delivery {} with drone {} from service point {}",
                            medDispatchRec.id(), droneId, servicePoint.id());
                }
            }
        }

        log.error("Could not find any valid path for delivery ID: {}", medDispatchRec.id());
        return IndividualDeliveryOutcome.notHandled();
    }

    public CalcDeliveryPathResponse calDeliveryPath(List<MedDispatchRec> medDispatchRecs){
        long requestStartNanos = System.nanoTime();
        long ilpWaitNanosBefore = ilpRepository.getTotalWaitNanos();
        log.info("Starting calcDeliveryPath with FAST algorithm");

        Map<LocalDate, List<MedDispatchRec>> groupByDate = groupByDate(medDispatchRecs);

        List<DroneAssignment> allAssignments = new ArrayList<>();

        // Dispatches that need to be retried on their own with the real path calculation,
        // either because the fast x1.5 move/cost estimate rejected them before any trip
        // ever formed, or because a trip they were grouped into failed the real check.
        List<MedDispatchRec> needsIndividualRetry = new ArrayList<>();

        for(Map.Entry<LocalDate, List<MedDispatchRec>> entry : groupByDate.entrySet()){
            LocalDate date = entry.getKey();
            List<MedDispatchRec> dailyDeliveries = entry.getValue();
            List<DroneAssignment> dailyAssignments = assignDeliveriesToDronesFast(dailyDeliveries);
            allAssignments.addAll(dailyAssignments);

            Set<Integer> assignedIds = new HashSet<>();
            for (DroneAssignment assignment : dailyAssignments) {
                for (MedDispatchRec rec : assignment.getMedDispatchRecs()) {
                    assignedIds.add(rec.id());
                }
            }
            for (MedDispatchRec medDispatchRec : dailyDeliveries) {
                if (!assignedIds.contains(medDispatchRec.id())) {
                    needsIndividualRetry.add(medDispatchRec);
                }
            }

            log.info("Created drone assignments for date: {}", date);
        }

        List<DronePath> dronePaths = new ArrayList<>();
        double totalCost = 0.0;
        int totalMoves = 0;

        for(DroneAssignment assignment: allAssignments){
            log.info("Calculating path for drone {}", assignment.getDrone().id());

            DroneAssignment completeAssignment = calcCompletePathFast(assignment);

            if (completeAssignment == null){
                needsIndividualRetry.addAll(assignment.getMedDispatchRecs());
                continue;
            }

            totalCost += completeAssignment.getTotalCost();
            totalMoves += (int) ceil(completeAssignment.getTotalMoves());

            DronePath dronePath = convertToDronePath(completeAssignment);
            dronePaths.add(dronePath);
        }

        if(!needsIndividualRetry.isEmpty()){
            log.info("Retrying {} deliveries individually", needsIndividualRetry.size());

            for(MedDispatchRec medDispatchRec : needsIndividualRetry){
                log.info("Attempting individual delivery for dispatch ID: {}", medDispatchRec.id());

                IndividualDeliveryOutcome outcome = attemptIndividualDelivery(medDispatchRec);
                if (outcome.handled()) {
                    totalCost += outcome.cost();
                    totalMoves += outcome.moves();
                    dronePaths.add(outcome.dronePath());
                }
            }
        }

        long totalElapsedMs = (System.nanoTime() - requestStartNanos) / 1_000_000;
        long ilpWaitMs = (ilpRepository.getTotalWaitNanos() - ilpWaitNanosBefore) / 1_000_000;
        log.info("calcDeliveryPath timing: dispatches={}, totalElapsedMs={}, ilpWaitMs={}",
                medDispatchRecs.size(), totalElapsedMs, ilpWaitMs);
        log.info("calcDeliveryPath completed - Total cost: {}, Total moves: {}", totalCost, totalMoves);
        return new CalcDeliveryPathResponse(totalCost, totalMoves, dronePaths);
    }


    public String calcDeliveryPathAsGeoJson(List<MedDispatchRec> medDispatchRecs) {
        log.info("Starting calcDeliveryPathAsGeoJson with {} deliveries", medDispatchRecs.size());

        CalcDeliveryPathResponse calcDeliveryPathResponse = calDeliveryPath(medDispatchRecs);

        if (calcDeliveryPathResponse.dronePaths() == null || calcDeliveryPathResponse.dronePaths().isEmpty()) {
            log.warn("No drone paths found, returning empty GeoJSON");
            return createEmptyGeoJson();
        }

        // Build GeoJSON FeatureCollection
        StringBuilder geoJson = new StringBuilder();
        geoJson.append("{\n");
        geoJson.append("  \"type\": \"FeatureCollection\",\n");
        geoJson.append("  \"features\": [\n");

        List<String> features = new ArrayList<>();
        int featureCount = 0;

        // Process each drone path
        for (DronePath dronePath : calcDeliveryPathResponse.dronePaths()) {
            log.info("Processing drone path for drone: {}", dronePath.droneId());

            // Extract the complete path from all delivery segments
            List<LngLat> completePath = extractCompletePathFromDronePath(dronePath);

            // Create a Feature for this path
            if (!completePath.isEmpty()) {
                String feature = createGeoJsonFeature(dronePath.droneId(), completePath, featureCount++);
                features.add(feature);
                log.info("Created GeoJSON feature with {} coordinates", completePath.size());
            }
        }

        // Join all features
        if (!features.isEmpty()) {
            geoJson.append(String.join(",\n", features));
            geoJson.append("\n");
        }

        geoJson.append("  ]\n");
        geoJson.append("}");

        log.info("GeoJSON generation completed with {} features", features.size());
        return geoJson.toString();
    }

    // Extract the complete path from a DronePath by combining all delivery segments.
    private List<LngLat> extractCompletePathFromDronePath(DronePath dronePath) {
        List<LngLat> completePath = new ArrayList<>();

        if (dronePath.deliveries() == null || dronePath.deliveries().isEmpty()) {
            return completePath;
        }

        // Combine all delivery segments into one continuous path
        for (Delivery delivery : dronePath.deliveries()) {
            if (delivery.flightPath() != null && !delivery.flightPath().isEmpty()) {

                // Skip the first point if identical to the last point in completePath
                int startIndex = 0;
                if (!completePath.isEmpty()) {
                    LngLat lastPoint = completePath.get(completePath.size() - 1);
                    LngLat firstPoint = delivery.flightPath().get(0);
                    if (arePointsEqual(lastPoint, firstPoint)) {
                        startIndex = 1; // Skip the duplicate point
                    }
                }

                // Add points from this segment
                for (int i = startIndex; i < delivery.flightPath().size(); i++) {
                    completePath.add(delivery.flightPath().get(i));
                }
            }
        }

        return completePath;
    }

    // Check if two LngLat points are equal within tolerance
    private boolean arePointsEqual(LngLat p1, LngLat p2) {
        return Math.abs(p1.lng() - p2.lng()) < TOLERANCE &&
                Math.abs(p1.lat() - p2.lat()) < TOLERANCE;
    }

    // Create GeoJSON Feature for a flight path
    private String createGeoJsonFeature(String droneId, List<LngLat> path, int featureIndex) {
        StringBuilder feature = new StringBuilder();

        feature.append("    {\n");
        feature.append("      \"type\": \"Feature\",\n");
        feature.append("      \"geometry\": {\n");
        feature.append("        \"type\": \"LineString\",\n");
        feature.append("        \"coordinates\": [\n");

        // Add coordinates
        List<String> coordinates = new ArrayList<>();
        for (LngLat point : path) {
            // Use sufficient precision for coordinates (16 decimal places)
            String coord = String.format("          [%.16f, %.16f]", point.lng(), point.lat());
            coordinates.add(coord);
        }

        feature.append(String.join(",\n", coordinates));
        feature.append("\n        ]\n");
        feature.append("      },\n");
        feature.append("      \"properties\": {\n");
        feature.append("        \"name\": \"Flight Path\",\n");
        feature.append("        \"type\": \"flight-path\",\n");
        feature.append(String.format("        \"droneId\": \"%s\"\n", droneId));
        feature.append("      }\n");
        feature.append("    }");

        return feature.toString();
    }

    // Get a color for a feature
    private String getColorForFeature(int index) {
        String[] colors = {"7f7f7f", "ff7f0e", "2ca02c", "d62728", "9467bd",
                "8c564b", "e377c2", "1f77b4", "7f7f7f", "bcbd22", "17becf"};
        return colors[index % colors.length];
    }

    // Create empty GeoJSON FeatureCollection
    private String createEmptyGeoJson() {
        return "{\n  \"type\": \"FeatureCollection\",\n  \"features\": []\n}";
    }

}