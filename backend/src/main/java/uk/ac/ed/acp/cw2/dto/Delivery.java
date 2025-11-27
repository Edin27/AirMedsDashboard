package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.List;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record Delivery(
        @NotNull (message ="Delivery: delivery id should not be null")
        Integer deliveryId,

        @NotNull (message = "Delivery: flight path should not be null")
        @Valid
        List<LngLat> flightPath

) {
}
