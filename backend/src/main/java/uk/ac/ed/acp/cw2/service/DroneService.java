package uk.ac.ed.acp.cw2.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.ac.ed.acp.cw2.dto.*;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.repository.IlpRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static java.lang.Math.ceil;
import static java.lang.Math.round;


@Slf4j
@Service
public class DroneService {

    public static final double STEP = 0.00015;
    private final IlpRepository ilpRepository;
    private final GeometricService geometricService;

    @Autowired
    public DroneService(IlpRepository ilpRepository, GeometricService geometricService) {
        this.ilpRepository = ilpRepository;
        this.geometricService = geometricService;
    }

    public List<Drone> getAllDrones(){
        return ilpRepository.getAllDrones();
    }

    public List<RestrictedAreaRequest> getAllRestrictedAreas(){
        return ilpRepository.getRestrictedAreas();
    }

    /**
     * Takes a String hasCooling and convert it to true if the hasCooling is not false
     *
     * @param hasCooling true or not false for drones with cooling, false otherwise
     * @return List of drone Ids as strings
     */
    public List<String> dronesWithCooling(boolean hasCooling) {
        log.info("Retrieving drones with cooling = {}", hasCooling);

        List<Drone> allDrones = ilpRepository.getAllDrones();

        List<String> droneIdsWithCooling = allDrones
                .stream()
                .filter(drone -> drone.capability().cooling().equals(hasCooling))
                .map(Drone::id)
                .toList();

        log.info("Found {} drones with cooling = {}", droneIdsWithCooling.size(), hasCooling);
        return droneIdsWithCooling;
    }

    /**
     * Take a drone id and return the corresponding drone details if id is valid
     *
     * @param id Provide drone ID
     * @return drone details
     */
    public Optional<Drone> droneDetailsById(String id) {
        log.info("Retrieving drone details with id = {}", id);

        List<Drone> allDrones = ilpRepository.getAllDrones();

        Optional<Drone> droneDetailsById = allDrones
                .stream()
                .filter(drone -> drone.id().equals(id))
                .findFirst();

        if (droneDetailsById.isPresent()) {
            log.info("Found drone details with id = {}", id);
        } else {
            log.warn("No drone details with id = {}", id);
        }

        return droneDetailsById;
    }

    /**
     * Take attribute name and value and return a list of drone ids
     * such that their attribute name fulfill the attribute value
     * @param attributeName the name of attribute of drone
     * @param attributeValue the value to be compared
     * @return a list of drone ids
     */
    public List<String> queryAsPath(String attributeName, String attributeValue){
        List<Drone> drones = ilpRepository.getAllDrones();
        Set<String> availableDrones = new HashSet<>();

        switch(attributeName.toLowerCase()){
            case "name":
                for(Drone drone : drones){
                    if(drone.name().equals(attributeValue)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "id":
                for(Drone drone : drones){
                    if(drone.id().equals(attributeValue)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "cooling":
                boolean hasCooling =  Boolean.parseBoolean(attributeValue);
                for(Drone drone : drones){
                    if (drone.capability().cooling().equals(hasCooling)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "heating":
                boolean hasHeating =  Boolean.parseBoolean(attributeValue);
                for(Drone drone : drones){
                    if (drone.capability().heating().equals(hasHeating)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "capacity":
                double capacity = Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().capacity().equals(capacity)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "maxmoves":
                int maxMoves = Integer.parseInt(attributeValue);
                for(Drone drone: drones){
                    if(drone.capability().maxMoves().equals(maxMoves)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "costpermove":
                double costPerMove = Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().costPerMove().equals(costPerMove)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "costinitial":
                double costInitial = Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().costInitial().equals(costInitial)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "costfinal":
                double costFinal =  Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().costFinal().equals(costFinal)){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            default: log.warn("queryAsPath: {} does not exist", attributeName);
        }
        return new ArrayList<>(availableDrones);
    }

    public List<String> queryGreater(String attributeName, String attributeValue){
        List<Drone> drones = ilpRepository.getAllDrones();
        Set<String> availableDrones = new HashSet<>();

        switch(attributeName.toLowerCase()){
            case "capacity":
                double capacity = Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().capacity() > capacity){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "maxmoves":
                int maxMoves = Integer.parseInt(attributeValue);
                for(Drone drone: drones){
                    if(drone.capability().maxMoves() > maxMoves){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "costpermove":
                double costPerMove = Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().costPerMove() > costPerMove){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "costinitial":
                double costInitial = Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().costInitial() > costInitial){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            case "costfinal":
                double costFinal =  Double.parseDouble(attributeValue);
                for(Drone drone : drones){
                    if(drone.capability().costFinal() > costFinal){
                        availableDrones.add(drone.id());
                    }
                }
                break;
            default: log.warn("queryGreater: {} does not exist", attributeName);
        }
        return new ArrayList<>(availableDrones);
    }

    public List<String> query(List<QueryRequest> queries) {
        List<Drone> allDrones = ilpRepository.getAllDrones();
        Set<String> availableDrones = new HashSet<>();
        for(Drone drone:  allDrones){
            availableDrones.add(drone.id());
        }

        for (QueryRequest query : queries) {
            if(availableDrones.isEmpty()){
                return new ArrayList<>();
            }
            switch (query.operator()) {
                case "=":
                    Set<String> equalIds = new HashSet<>(queryAsPath(query.attribute(), query.value()));
                    availableDrones.retainAll(equalIds);
                    break;
                case "!=":
                    Set<String> equalIds1 = new HashSet<>(queryAsPath(query.attribute(), query.value()));
                    availableDrones.removeAll(equalIds1);
                    break;
                case ">":
                    Set<String> greaterIds = new HashSet<>(queryGreater(query.attribute(), query.value()));
                    availableDrones.retainAll(greaterIds);
                    break;
                case "<":
                    Set<String> greaterIds1 = new HashSet<>(queryGreater(query.attribute(), query.value()));
                    availableDrones.removeAll(greaterIds1);
                    if(availableDrones.isEmpty()){
                        return new ArrayList<>();
                    }
                    Set<String> equalIds2 = new HashSet<>(queryAsPath(query.attribute(), query.value()));
                    availableDrones.removeAll(equalIds2);
                    break;
                default: log.warn("query: invalid operator {}", query.operator());
            }
        }
            return new ArrayList<>(availableDrones);
        }

    /**
     * Check if all medDispatchRec date and time match the availability of a drone at a service point
     * @param medDispatchRecs
     * @param droneAtServicePoint
     * @return available drone's id, or null if not available for all dispatches
     */
    public String availableDroneForMedByDateTime(List<MedDispatchRec> medDispatchRecs, DroneAtServicePoint droneAtServicePoint) {
        // Check each dispatch against the drone's availability
        for (MedDispatchRec medDispatchRec : medDispatchRecs) {
            LocalDate medDate = medDispatchRec.date();
            LocalTime medTime = medDispatchRec.time();

            boolean matchFound = false;

            // Find any availability window that matches this dispatch
            for (DroneAvailability availability : droneAtServicePoint.availability()) {
                boolean dateMatches = (medDate == null) || medDate.getDayOfWeek().equals(availability.dayOfWeek());
                boolean timeMatches = (medTime == null) ||
                        (!medTime.isBefore(availability.from()) && !medTime.isAfter(availability.until()));

                if (dateMatches && timeMatches) {
                    matchFound = true;
                    break;
                }
            }

            // If this dispatch doesn't match any availability, drone is not available
            if (!matchFound) {
                log.debug("Drone {} rejected: no availability window matches dispatch {} (date={}, time={})",
                        droneAtServicePoint.id(), medDispatchRec.id(), medDate, medTime);
                return null;
            }
        }

        // All dispatches matched at least one availability window
        return droneAtServicePoint.id();
    }

    /**
     * Check if all medDispatchRec date and time match the availability of any drone at a service point
     * @param medDispatchRecs
     * @param dronesForServicePoint
     * @return a pair : (service point id, available drone id)
     */
    public Pair<Integer, List<String>> spOfAvailableDrone(List<MedDispatchRec> medDispatchRecs, DronesForServicePoint dronesForServicePoint) {
        List<String> availableDrones = new ArrayList<>();
        for (DroneAtServicePoint droneAtServicePoint : dronesForServicePoint.drones()) {
            availableDrones.add(availableDroneForMedByDateTime(medDispatchRecs, droneAtServicePoint));
        }
        availableDrones.removeIf(Objects::isNull);
        return Pair.of(dronesForServicePoint.servicePointId(), availableDrones);
    }

    /**
     * Check if all medDispatchRec date and time match the availability of any drone at any service point
     * @param medDispatchRecs
     * @param dronesForServicePoints
     * @return a list of pair with service point id and corresponding available drone ids
     */
    public List<Pair<Integer, List<String>>> allAvailableDronesFromSP(List<MedDispatchRec> medDispatchRecs, List<DronesForServicePoint> dronesForServicePoints) {
        List<Pair<Integer, List<String>>> availableDronesAtSP = new ArrayList<>();
        for(DronesForServicePoint dronesForSP : dronesForServicePoints){
            availableDronesAtSP.add(spOfAvailableDrone(medDispatchRecs, dronesForSP));
        }
        return availableDronesAtSP;
    }


    public double totalDistance(LngLat servicePoint, List<LngLat> deliveries){
        if(deliveries.isEmpty()){
            return 0.0;
        }
        double totalDistance = 0.0;
        LngLat currentLocation = servicePoint;
        Set<LngLat> unvisited = new HashSet<>(deliveries);

        // Use greedy nearest neighbour approach
        while(!unvisited.isEmpty()){
            LngLat nearest = null;
            double minDistance = Double.MAX_VALUE;

            for(LngLat delivery : unvisited){
                double distance = geometricService.distanceTo(new LngLatPairRequest(delivery, currentLocation));
                if(distance < minDistance){
                    minDistance = distance;
                    nearest = delivery;
                }
            }

            totalDistance += minDistance;
            currentLocation = nearest;
            unvisited.remove(nearest);
        }
        // Return to service point
        totalDistance += geometricService.distanceTo(new LngLatPairRequest(servicePoint, currentLocation));
        return totalDistance;
    }

    public boolean canDroneHandleMaxCost(List<MedDispatchRec> medDispatchRecs, Drone drone, ServicePoint servicePoint) {

        if (drone.capability() == null) {
            log.warn("Drone {} has no capability data, cannot evaluate cost constraints", drone.id());
            return false;
        }

        List<LngLat> deliveryLocations = medDispatchRecs.stream()
                                        .map(MedDispatchRec::delivery)
                                        .toList();

        LngLat servicePtLngLat = new LngLat(servicePoint.location().lng(), servicePoint.location().lat());
        double totalDistance = totalDistance(servicePtLngLat, deliveryLocations);

        int totalMoves = (int)(ceil(totalDistance / STEP))
                            + medDispatchRecs.size(); // each delivery needs a hover which is counted as 1 move

        double totalFlightCost = totalMoves * drone.capability().costPerMove()
                + drone.capability().costInitial()
                + drone.capability().costFinal();


        double costPerDelivery = totalFlightCost/medDispatchRecs.size();

        for(MedDispatchRec medDispatchRec : medDispatchRecs){
            Double maxCost = medDispatchRec.requirements().maxCost();
            if(maxCost != null && costPerDelivery > maxCost){
                return false;
            }
        }
        return true;
    }

    public Set<String> fulfillMaxCostMoveDrones(
            List<MedDispatchRec> medDispatchRecs,
            List<Pair<Integer, List<String>>> availableDroneIdAndSPId){

        List<Drone> allDrones = ilpRepository.getAllDrones();
        List<ServicePoint> servicePoints = ilpRepository.getServicePoints();
        Set<String> availableDroneIds = new HashSet<>();

        for (Pair<Integer, List<String>> pair : availableDroneIdAndSPId) {
            Integer servicePointId = pair.getLeft();
            List<String> droneIds = pair.getRight();

            // Find the ServicePoint object
            ServicePoint servicePoint = servicePoints.stream()
                    .filter(sp -> sp.id().equals(servicePointId))
                    .findFirst()
                    .orElse(null);

            if (servicePoint == null) {
                log.warn("Service point with ID {} not found", servicePointId);
                continue;
            }

            // Check each drone at this service point
            for (String droneId : droneIds) {
                // Find the Drone object
                Drone drone = allDrones.stream()
                        .filter(d -> d.id().equals(droneId))
                        .findFirst()
                        .orElse(null);

                if (drone == null) {
                    log.warn("Drone with ID {} not found", droneId);
                    continue;
                }

                // Check if drone can handle the cost constraints
                if (canDroneHandleMaxCost(medDispatchRecs, drone, servicePoint)) {
                    availableDroneIds.add(droneId);
                } else {
                    log.debug("Drone {} rejected: estimated cost per delivery exceeds maxCost", droneId);
                }
            }
        }
        return availableDroneIds;
    }

    public Set<String> fulfillCapacityDroneId(
            List<MedDispatchRec> medDispatchRecs,
            Set<String> droneIds
    ){
        Set<String> availableDroneIds = new HashSet<>();
        double totalCapacity = medDispatchRecs.stream()
                .mapToDouble(rec -> rec.requirements().capacity())
                .sum();

        for(String droneId: droneIds){
            Optional<Drone> droneOpt = droneDetailsById(droneId);
            if(droneOpt.isPresent()){
                Drone drone = droneOpt.get();
                if(drone.capability() != null && drone.capability().capacity() >= totalCapacity){
                    availableDroneIds.add(droneId);
                } else {
                    log.debug("Drone {} rejected: capacity check failed (required {}, drone capability {})",
                            droneId, totalCapacity, drone.capability() == null ? "null" : drone.capability().capacity());
                }
            } else {
                log.debug("Drone {} rejected: drone details not found", droneId);
            }
        }
        return availableDroneIds;
    }

    public boolean hasCoolingReq(MedDispatchRec medDispatchRec) {
        Boolean cooling = medDispatchRec.requirements().cooling();
        return Boolean.TRUE.equals(cooling);
    }

    public boolean hasHeatingReq(MedDispatchRec medDispatchRec) {
        Boolean heating = medDispatchRec.requirements().heating();
        return Boolean.TRUE.equals(heating);
    }

    public Set<String> fulfillCoolHeatDroneId(
            List<MedDispatchRec> medDispatchRecs,
            Set<String> droneIds
    ){
        Set<String> availableDroneIds = new HashSet<>();
        boolean reqCooling = false;
        boolean reqHeating = false;

        for(MedDispatchRec medDispatchRec : medDispatchRecs) {
            if(hasCoolingReq(medDispatchRec)){
                reqCooling = true;
            }
            if(hasHeatingReq(medDispatchRec)){
                reqHeating = true;
            }
        }

        for (String droneId : droneIds) {
            Optional<Drone> droneOpt = droneDetailsById(droneId);
            if (droneOpt.isPresent() && droneOpt.get().capability() != null) {
                Drone drone = droneOpt.get();
                boolean droneHasCooling = drone.capability().cooling().equals(Boolean.TRUE);
                boolean droneHasHeating = drone.capability().heating().equals(Boolean.TRUE);

                // Drone must have cooling if required, and must have heating if required
                if ((!reqCooling || droneHasCooling) && (!reqHeating || droneHasHeating)) {
                    availableDroneIds.add(droneId);
                } else {
                    log.debug("Drone {} rejected: cooling/heating mismatch (requires cooling={}, heating={}; "
                                    + "drone has cooling={}, heating={})",
                            droneId, reqCooling, reqHeating, droneHasCooling, droneHasHeating);
                }
            }
        }
        return  availableDroneIds;
    }

    public List<String> queryAvailableDrones(List<MedDispatchRec> medDispatchRecs) {
        log.info("Retrieving available Drones");
        List<DronesForServicePoint> dronesForServicePoints = ilpRepository.getDronesForServicePoint();
        List<Drone> allDrones = ilpRepository.getAllDrones();
        Set<String> availableDroneIds;

        if (dronesForServicePoints.isEmpty() || allDrones.isEmpty()) {
            log.warn("No drones for service point found");
            return Collections.emptyList();
        }

        List<Pair<Integer, List<String>>> availableDroneIdAndSPId = allAvailableDronesFromSP(
                                                                    medDispatchRecs,
                                                                    dronesForServicePoints);

        availableDroneIds = fulfillMaxCostMoveDrones(medDispatchRecs, availableDroneIdAndSPId);

        availableDroneIds = fulfillCapacityDroneId(medDispatchRecs, availableDroneIds);

        availableDroneIds = fulfillCoolHeatDroneId(medDispatchRecs, availableDroneIds);

        return new ArrayList<>(availableDroneIds);
    }
}

