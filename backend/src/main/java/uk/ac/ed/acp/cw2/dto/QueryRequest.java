package uk.ac.ed.acp.cw2.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record QueryRequest(
        @NotBlank(message = "QueryRequest: attribute should not be blank")
        String attribute,

        @NotBlank(message = "QueryRequest: operator should not be blank")
        String operator,

        @NotBlank(message = "QueryRequest: value should not be blank")
        String value
) {
}
