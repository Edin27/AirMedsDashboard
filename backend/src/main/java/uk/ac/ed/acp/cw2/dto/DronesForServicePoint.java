package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record DronesForServicePoint(

        @NotNull (message = "DronesForServicePoint: service point id should not be null")
        Integer servicePointId,

        @NotNull (message = "DronesForServicePoint: list of drones and availability should not be null")
        @Valid
        List<DroneAtServicePoint> drones
) {}
