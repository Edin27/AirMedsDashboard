package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.time.LocalDate;
import java.time.LocalTime;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record MedDispatchRec(
        @NotNull(message = "MedDispatchRec: id should not be null")
        Integer id,

        LocalDate date,
        LocalTime time,

        @NotNull (message = "MedDispatchRec: requirements should not be null")
        @Valid
        DispatchRequirements requirements,

        @NotNull (message = "MedDispatchRec: delivery destination should not be null")
        @Valid
        LngLat delivery
) {}
