package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record CalcDeliveryPathResponse(
        @NotNull (message = "CalcDeliveryPath: total cost should not be null")
        @Positive(message = "CalcDeliveryPath: total cost should be positive")
        Double totalCost,

        @NotNull (message = "CalcDeliveryPath: total moves should not be null")
        @Positive (message = "CalcDeliveryPath: total moves should be positive")
        Integer totalMoves,

        @NotNull  (message = "CalcDeliveryPath: drone paths should not be null")
        @Valid
        List<DronePath> dronePaths
) {
}
