package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record DroneAvailability(
        @NotNull (message ="DroneAvailability: day of week should not be null")
        DayOfWeek dayOfWeek,

        @NotNull (message ="DroneAvailability: start time should not be null")
        LocalTime from,

        @NotNull (message ="DroneAvailability: end time should not be null")
        LocalTime until
) {}
