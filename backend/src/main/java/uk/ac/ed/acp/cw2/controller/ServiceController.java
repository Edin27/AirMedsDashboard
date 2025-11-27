package uk.ac.ed.acp.cw2.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.ac.ed.acp.cw2.dto.LngLatPairRequest;
import uk.ac.ed.acp.cw2.dto.IsInRegionRequest;
import uk.ac.ed.acp.cw2.dto.NextPositionRequest;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.service.GeometricService;

import java.net.URL;

/**
 * Controller class that handles various HTTP endpoints for the application.
 * Provides functionality for serving the index page, retrieving a static UUID,
 * and managing key-value pairs through POST requests.
 */
@RestController()
@RequestMapping("/api/v1")
public class ServiceController {

    private static final Logger logger = LoggerFactory.getLogger(ServiceController.class);
    private final GeometricService geometricService;

    public ServiceController(GeometricService geometricService) {
        this.geometricService = geometricService;
    }


    @Value("${ilp.service.url}")
    public URL serviceUrl;


    @GetMapping("/")
    public String index() {
        return "<html><body>" +
                "<h1>Welcome from ILP</h1>" +
                "<h4>ILP-REST-Service-URL:</h4> <a href=\"" + serviceUrl + "\" target=\"_blank\"> " + serviceUrl+ " </a>" +
                "</body></html>";
    }

    @GetMapping("/uid")
    public String uid() {
        return "s2484263";
    }

    @PostMapping("/distanceTo")
    public ResponseEntity<Double> distanceTo(@RequestBody @Valid LngLatPairRequest lngLatPairRequest) {
        logger.info("distanceTo endpoint called");
        return ResponseEntity.ok(geometricService.distanceTo(lngLatPairRequest));
    }

    @PostMapping("/isCloseTo")
    public ResponseEntity<Boolean> isCloseTo(@RequestBody @Valid LngLatPairRequest lngLatPairRequest) {
        logger.info("isCloseTo endpoint called");
        return ResponseEntity.ok(geometricService.isCloseTo(lngLatPairRequest));
    }

    @PostMapping("/nextPosition")
    public ResponseEntity<LngLat> nextPosition(@RequestBody @Valid NextPositionRequest nextPositionRequest) {
        logger.info("nextPosition endpoint called");
        return ResponseEntity.ok(geometricService.nextPosition(nextPositionRequest));
    }

    @PostMapping("/isInRegion")
    public ResponseEntity<Boolean> isInRegion(@RequestBody @Valid IsInRegionRequest isInRegionRequest) {
        logger.info("isInRegion endpoint called");
        return  ResponseEntity.ok(geometricService.isInRegion(isInRegionRequest));
    }

}
