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
public record DroneAtServicePoint(
        @NotNull (message = "DroneAtServicePoint: Drone id should not be null")
        String id,

        @NotNull (message = "DroneAtServicePoint: Drone availability should not be null")
        @Valid
        List<DroneAvailability> availability
) {}
