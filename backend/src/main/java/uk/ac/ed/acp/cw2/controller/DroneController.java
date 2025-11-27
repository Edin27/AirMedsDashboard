package uk.ac.ed.acp.cw2.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.ac.ed.acp.cw2.dto.*;
import uk.ac.ed.acp.cw2.repository.IlpRepository;
import uk.ac.ed.acp.cw2.service.DroneService;
import uk.ac.ed.acp.cw2.service.PathService;

import java.util.List;
import java.util.Optional;

@RestController()
@RequestMapping("/api/v1")
public class DroneController {

    private static final Logger logger = LoggerFactory.getLogger(DroneController.class);
    private final DroneService droneService;
    private final IlpRepository ilpRepository;
    private final PathService pathService;

    @Autowired
    public DroneController(
            DroneService droneService,
            IlpRepository ilpRepository,
            PathService pathService) {
        this.droneService = droneService;
        this.ilpRepository = ilpRepository;
        this.pathService = pathService;
    }

    /**
     * Returns list of drone Ids that have cooling capability matching the state
     * @param state true or false
     * @return List of drone Ids
     */
    @GetMapping("/dronesWithCooling/{state}")
    public ResponseEntity<List<String>> dronesWithCooling(@PathVariable boolean state){
        logger.info("dronesWithCooling/{} endpoint called", state);
        return ResponseEntity.ok(droneService.dronesWithCooling(state));
    }

    @GetMapping("/droneDetails/{id}")
    public ResponseEntity<Drone> droneDetails(@PathVariable String id){
        logger.info("droneDetails/{} endpoint called", id);
        Optional<Drone> droneDetailById = droneService.droneDetailsById(id);
        return droneDetailById.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/queryAsPath/{attributeName}/{attributeValue}")
    public ResponseEntity<List<String>> queryAsPath(@PathVariable String attributeName, @PathVariable String attributeValue){
        logger.info("queryAsPath/{}/{} endpoint called", attributeName, attributeValue);
        return ResponseEntity.ok(droneService.queryAsPath(attributeName, attributeValue));
    }

    @PostMapping("/query")
    public ResponseEntity<List<String>> query(@RequestBody @Valid List<QueryRequest> queries){
        logger.info("query endpoint called");
        return ResponseEntity.ok(droneService.query(queries));
    }

    @PostMapping("/queryAvailableDrones")
    public ResponseEntity<List<String>> queryAvailableDrones(@RequestBody @Valid List<MedDispatchRec> medDispatchRecs){
        logger.info("queryAvailableDrones endpoint called");
        return ResponseEntity.ok(droneService.queryAvailableDrones(medDispatchRecs));
    }

    @PostMapping("/calcDeliveryPath")
    public ResponseEntity<CalcDeliveryPathResponse> calcDeliveryPath(@RequestBody @Valid List<MedDispatchRec> medDispatchRecs){
        logger.info("calcDeliveryPath endpoint called");
        return ResponseEntity.ok(pathService.calDeliveryPath(medDispatchRecs));
    }

    @PostMapping("/calcDeliveryPathAsGeoJson")
    public ResponseEntity<String> calcDeliveryPathAsGeoJson(@RequestBody @Valid List<MedDispatchRec> medDispatchRecs){
        logger.info("calcDeliveryPathAsGeoJson endpoint called");
        String geoJson = pathService.calcDeliveryPathAsGeoJson(medDispatchRecs);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(geoJson);
    }

    @GetMapping("/drones")
    public ResponseEntity<List<Drone>> getAllDrones(){
        logger.info("drones endpoint called");
        return ResponseEntity.ok(droneService.getAllDrones());
    }

    @GetMapping("/restrictedAreas")
    public ResponseEntity<List<RestrictedAreaRequest>> getAllRestrictedAreas(){
        logger.info("restricted areas endpoint called");
        return ResponseEntity.ok(droneService.getAllRestrictedAreas());
    }

}