package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record DispatchRequirements(
        @NotNull (message = "DispatchRequirements: capacity should not be null")
        @Positive (message = "Capacity must be positive")
        Double capacity,
        Boolean cooling,
        Boolean heating,
        Double maxCost
) {
}
