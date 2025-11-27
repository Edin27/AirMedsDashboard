package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.validation.ValidAngle;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record NextPositionRequest(
        @NotNull(message = "Start position should not be null")
        @Valid
        LngLat start,

        @NotNull(message = "Angle should not be null")
        @ValidAngle
        Double angle) {}

