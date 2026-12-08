package in.instello.annotations.validations;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.module.institution.dto.UpdateInstitutionDetailsRequest;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class NullOrNotBlankTest {

  @Test
  void acceptsNullAndNonBlankText() {
    try (var factory = Validation.buildDefaultValidatorFactory()) {
      var validator = factory.getValidator();

      assertThat(validator.validate(new UpdateInstitutionDetailsRequest(null, null))).isEmpty();
      assertThat(
              validator.validate(
                  new UpdateInstitutionDetailsRequest("  Example Institution  ", null)))
          .isEmpty();
      for (String blank : new String[] {"", " \t\n", "\u00A0"}) {
        assertThat(validator.validate(new UpdateInstitutionDetailsRequest(blank, null)))
            .singleElement()
            .satisfies(
                violation -> assertThat(violation.getMessage()).isEqualTo("must not be blank"));
      }
    }
  }
}
