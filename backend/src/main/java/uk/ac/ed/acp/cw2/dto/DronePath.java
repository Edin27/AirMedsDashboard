package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record DronePath(
        @NotBlank(message = "DronePath: drone id should not be blank")
        String droneId,

        @NotNull(message = "DronePath: deliveries should not be blank")
        @Valid
        List<Delivery> deliveries
) {
}
