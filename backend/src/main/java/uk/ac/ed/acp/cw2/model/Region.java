package uk.ac.ed.acp.cw2.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.validation.ValidRegion;

import java.util.List;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record Region(

        @NotBlank(message = "Name should not be blank")
        String name,

        @NotNull(message = "Vertices should not be null")
        @Size(min = 4, message = "Polygon must have at least 4 vertices (ie: 3 unique + closing vertex)")
        @ValidRegion(message = "First and last vertices should be the same for a closed polygon")
        List<@NotNull(message = "Vertex should not be null") @Valid LngLat> vertices) {}
