package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.model.Capability;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record Drone(
        //@NotBlank (message = "Drone name should not be null" )
        String name,

        @NotBlank(message = "Drone ID should not be blank")
        String id,

        @NotNull(message = "Drone capability should not be null")
        @Valid
        Capability capability
                     ) {}
