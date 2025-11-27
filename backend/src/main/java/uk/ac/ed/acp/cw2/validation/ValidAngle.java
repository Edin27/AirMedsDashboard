package uk.ac.ed.acp.cw2.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AngleValidator.class)
@Documented
public @interface ValidAngle {
    String message() default "Angle must in range [0, 360) and is one of the 16 angles where each angle is 22.5 deg apart";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
