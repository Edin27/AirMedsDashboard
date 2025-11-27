package uk.ac.ed.acp.cw2.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.List;

public class RegionValidator implements ConstraintValidator<ValidRegion, List<LngLat>> {
    @Override
    public boolean isValid(List<LngLat> vertices, ConstraintValidatorContext context) {
        //Let @NotNull handle null values
        if (vertices == null || vertices.isEmpty()) {
            return true;
        }

        LngLat first = vertices.getFirst();
        LngLat last = vertices.getLast();

        if (first == null || last == null ||
            first.lng() == null || first.lat() == null ||
            last.lng() == null || last.lat() == null) {
            return false;
        }

        //Check if the region is closed (ie: first and last vertices are the same)
        return first.equals(last);
    }
}
