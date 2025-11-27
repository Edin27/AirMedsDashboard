package uk.ac.ed.acp.cw2.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RegionValidator.class)
@Documented
public @interface ValidRegion {
    String message() default "Region must be closed";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
