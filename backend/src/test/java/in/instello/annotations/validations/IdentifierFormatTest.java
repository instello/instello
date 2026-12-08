package in.instello.annotations.validations;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.module.institution.dto.CreateInstitutionRequest;
import in.instello.module.institution.dto.UpdateInstitutionSlugRequest;
import in.instello.module.program.dto.CreateProgramRequest;
import in.instello.module.subjectCatalog.dto.CreateSubjectRequest;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class IdentifierFormatTest {

  @Test
  void validatesInstitutionCodeAndRespectsTheColumnLength() {
    try (var factory = Validation.buildDefaultValidatorFactory()) {
      var validator = factory.getValidator();

      assertThat(validator.validateValue(CreateInstitutionRequest.class, "code", "NORTH-2026"))
          .isEmpty();
      for (String invalid : new String[] {null, "", "North Campus", "N/1", "A".repeat(256)}) {
        assertThat(validator.validateValue(CreateInstitutionRequest.class, "code", invalid))
            .isNotEmpty();
      }
    }
  }

  @Test
  void appliesTheSameFormatToInstitutionSlugsAndProgramAndSubjectAliases() {
    try (var factory = Validation.buildDefaultValidatorFactory()) {
      var validator = factory.getValidator();

      assertThat(validator.validate(new UpdateInstitutionSlugRequest(" North-Campus "))).isEmpty();
      assertThat(validator.validateValue(CreateProgramRequest.class, "alias", "BTech-2")).isEmpty();
      assertThat(validator.validateValue(CreateSubjectRequest.class, "alias", "CS101")).isEmpty();

      for (String invalid : new String[] {"", "a b", "a/b", "-ab", "ab-"}) {
        assertThat(validator.validate(new UpdateInstitutionSlugRequest(invalid))).isNotEmpty();
        assertThat(validator.validateValue(CreateProgramRequest.class, "alias", invalid))
            .isNotEmpty();
        assertThat(validator.validateValue(CreateSubjectRequest.class, "alias", invalid))
            .isNotEmpty();
      }

      assertThat(validator.validateValue(CreateProgramRequest.class, "alias", null)).isNotEmpty();
    }
  }
}
