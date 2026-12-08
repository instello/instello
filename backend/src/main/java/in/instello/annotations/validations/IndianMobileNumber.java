package in.instello.annotations.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates an Indian mobile number with an optional +91, 91, or 0 prefix. Combine with a
 * required-value constraint when the number must be supplied.
 */
@Documented
@Constraint(validatedBy = {})
@Pattern(regexp = IndianMobileNumber.REGEXP)
@Size(min = 10, max = 15)
@ReportAsSingleViolation
@Target({
  ElementType.FIELD,
  ElementType.METHOD,
  ElementType.PARAMETER,
  ElementType.ANNOTATION_TYPE,
  ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
public @interface IndianMobileNumber {

  String REGEXP = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$";

  String message() default "Enter a valid Indian mobile number";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
