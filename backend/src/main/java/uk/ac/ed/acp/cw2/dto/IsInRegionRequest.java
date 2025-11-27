package uk.ac.ed.acp.cw2.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.model.Region;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record IsInRegionRequest(
        @NotNull(message = "Position should not be null")
        @Valid
        LngLat position,

        @NotNull(message = "Region should not be null")
        @Valid
        Region region) {}
