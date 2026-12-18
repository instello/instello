package in.instello.module.program.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@SuppressWarnings("NullAway") // passes null on purpose
class ProgramRequestValidationTest {

  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  private static Set<String> violatedFields(Object value) {
    return VALIDATOR.validate(value).stream()
        .map(violation -> violation.getPropertyPath().toString())
        .collect(Collectors.toSet());
  }

  @Test
  void validCreateRequestPasses() {
    assertThat(violatedFields(new CreateProgramRequest("Computer Engineering", "cs-eng")))
        .isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " "})
  void createRequiresANonBlankName(String name) {
    assertThat(violatedFields(new CreateProgramRequest(name, "cs"))).containsExactly("name");
  }

  @Test
  void nameIsLimitedTo60Characters() {
    assertThat(violatedFields(new CreateProgramRequest("a".repeat(60), "cs"))).isEmpty();
    assertThat(violatedFields(new CreateProgramRequest("a".repeat(61), "cs")))
        .containsExactly("name");
    assertThat(violatedFields(new UpdateProgramNameRequest("a".repeat(61))))
        .containsExactly("name");
  }

  @Test
  void createRequiresAnAliasInTheIdentifierFormat() {
    assertThat(violatedFields(new CreateProgramRequest("Computer", null))).containsExactly("alias");
    assertThat(violatedFields(new CreateProgramRequest("Computer", "has space")))
        .containsExactly("alias");
    assertThat(violatedFields(new CreateProgramRequest("Computer", "-bad-")))
        .containsExactly("alias");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " "})
  void nameUpdateRejectsBlankName(String name) {
    assertThat(violatedFields(new UpdateProgramNameRequest(name))).containsExactly("name");
  }

  @Test
  void aliasUpdateAndAliasCheckUseTheSameAliasRules() {
    assertThat(violatedFields(new UpdateProgramAliasRequest("new-alias"))).isEmpty();
    assertThat(violatedFields(new UpdateProgramAliasRequest("bad alias"))).containsExactly("alias");
    assertThat(violatedFields(new UpdateProgramAliasRequest(null))).containsExactly("alias");

    assertThat(violatedFields(new ProgramAliasAvailabilityRequest("cs"))).isEmpty();
    assertThat(violatedFields(new ProgramAliasAvailabilityRequest(null))).containsExactly("alias");
    assertThat(violatedFields(new ProgramAliasAvailabilityRequest("bad alias")))
        .containsExactly("alias");
  }
}
