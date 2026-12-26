package in.instello.module.subjectCatalog.dto;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.module.subjectCatalog.Subject;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

@SuppressWarnings("NullAway") // passes null on purpose
class SubjectRequestValidationTest {

  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  private static Set<String> violatedFields(Object value) {
    return VALIDATOR.validate(value).stream()
        .map(violation -> violation.getPropertyPath().toString())
        .collect(Collectors.toSet());
  }

  @Test
  void validCreateRequestPassesAndDescriptionIsOptional() {
    assertThat(violatedFields(new CreateSubjectRequest("Maths", "MAT101", "#1E88E5", "math", null)))
        .isEmpty();
  }

  @Test
  void createReportsAllMissingRequiredFields() {
    assertThat(violatedFields(new CreateSubjectRequest(null, null, null, null, null)))
        .containsExactlyInAnyOrder("name", "code", "colorHash", "alias");
  }

  @Test
  void createRejectsInvalidAliasFormat() {
    assertThat(
            violatedFields(
                new CreateSubjectRequest("Maths", "MAT101", "#1E88E5", "has space", null)))
        .containsExactly("alias");
  }

  @Test
  void updateRejectsBlankValuesButAllowsEmptyUpdate() {
    assertThat(violatedFields(new UpdateSubjectRequest(" ", " ", " ", null)))
        .containsExactlyInAnyOrder("name", "code", "colorHash");
    assertThat(violatedFields(new UpdateSubjectRequest(null, null, null, null))).isEmpty();
  }

  @Test
  void applyToStripsValuesClearsBlankDescriptionAndKeepsAliasAndArchive() {
    Subject subject =
        Subject.builder()
            .name("Maths")
            .code("MAT101")
            .alias("math")
            .colorHash("#1E88E5")
            .description("Core")
            .archive(true)
            .build();

    new UpdateSubjectRequest(" Applied Maths ", " MAT102 ", null, "  ").applyTo(subject);

    assertThat(subject.getName()).isEqualTo("Applied Maths");
    assertThat(subject.getCode()).isEqualTo("MAT102");
    assertThat(subject.getColorHash()).isEqualTo("#1E88E5");
    assertThat(subject.getDescription()).isNull();
    assertThat(subject.getAlias()).isEqualTo("math");
    assertThat(subject.isArchive()).isTrue();
  }
}
