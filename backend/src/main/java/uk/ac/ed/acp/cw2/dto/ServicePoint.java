package uk.ac.ed.acp.cw2.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import uk.ac.ed.acp.cw2.model.LngLat;

public record ServicePoint(
        @NotBlank(message = "ServicePoint: name should not be null")
        String name,

        @NotNull (message = "ServicePoint: id should not be null")
        Integer id,

        @NotNull (message = "ServicePoint: location should not be null")
        @Valid
        LngLat location
) {
}
