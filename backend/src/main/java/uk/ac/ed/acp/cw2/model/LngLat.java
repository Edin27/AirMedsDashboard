package uk.ac.ed.acp.cw2.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import org.hibernate.validator.constraints.Range;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record LngLat(

        @NotNull(message = "Longitude should not be null")
        @Range(min = -180, max = 180, message = "Longitude should be a finite number in range [-180, 180]")
        Double lng,

        @NotNull(message = "Latitude should not be null")
        @Range(min = -90, max = 90, message = "Latitude should be a finite number in range [-90, 90]")
        Double lat) {}
