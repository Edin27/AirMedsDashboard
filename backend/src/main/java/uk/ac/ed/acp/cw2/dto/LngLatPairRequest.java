package uk.ac.ed.acp.cw2.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.model.LngLat;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record LngLatPairRequest(
        @NotNull(message = "Position 1 should not be null")
        @Valid
        LngLat position1,

        @NotNull(message = "Position 2 should not be null")
        @Valid
        LngLat position2) {}
