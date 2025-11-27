package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import uk.ac.ed.acp.cw2.model.LngLat;
import uk.ac.ed.acp.cw2.validation.ValidRegion;

import java.util.List;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record RestrictedAreaRequest(
        @NotNull (message = "RestrictedArea: name should not be null")
        String name,

        @NotNull (message = "RestrictedArea: id should not be null")
        Integer id,

        @NotNull(message = "Vertices should not be null")
        @Size(min = 5, max =5, message = "Restricted area must be rectangular (ie: 4 unique + closing vertex)")
        @ValidRegion(message = "First and last vertices should be the same for a closed polygon")
        List<@NotNull(message = "Vertex should not be null") @Valid LngLat> vertices
) {
}
