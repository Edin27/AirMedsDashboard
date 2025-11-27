package uk.ac.ed.acp.cw2.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AngleValidator implements ConstraintValidator<ValidAngle, Double> {
    @Override
    public boolean isValid(Double angle, ConstraintValidatorContext context) {
        //Let @NotNull handle null values
        if (angle == null) {
            return true;
        }
        return angle >= 0 && angle < 360 && (angle % 22.5 == 0);
    }
}
