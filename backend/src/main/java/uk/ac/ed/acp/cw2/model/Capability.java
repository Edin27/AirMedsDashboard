package uk.ac.ed.acp.cw2.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record Capability(
        @NotNull (message = "Drone cooling capability should not be null")
        Boolean cooling,

        @NotNull (message = "Drone heating capability should not be null")
        Boolean heating,

        @NotNull(message = "Drone capacity should not be null")
        Double capacity,

        @NotNull (message = "Drone max move should not be null")
        Integer maxMoves,

        @NotNull (message = "Drone cost per move should not be null")
        Double costPerMove,

        @NotNull (message = "Drone cost initial should not be null")
        Double costInitial,

        @NotNull (message = "Drone cost final should not be null")
        Double costFinal
) {
}
