package in.instello.module.student.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import in.instello.common.exceptions.BadRequestException;
import in.instello.module.student.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

class UpdateStudentRequestTest {

  private final JsonMapper mapper = JsonMapper.builder().build();
  private final Student student =
      Student.builder()
          .fatherPrimaryPhoneNumber("9876543210")
          .motherPrimaryPhoneNumber("9876543211")
          .build();

  @Test
  void leavesOmittedParentPhonesUnchanged() {
    apply(
        """
        {"firstName":"Ananya"}
        """);

    assertThat(student.getFirstName()).isEqualTo("Ananya");
    assertThat(student.getFatherPrimaryPhoneNumber()).isEqualTo("9876543210");
    assertThat(student.getMotherPrimaryPhoneNumber()).isEqualTo("9876543211");
  }

  @Test
  void clearsOnlyTheParentPhoneExplicitlySetToNull() {
    apply(
        """
        {"fatherPrimaryPhoneNumber":null}
        """);

    assertThat(student.getFatherPrimaryPhoneNumber()).isNull();
    assertThat(student.getMotherPrimaryPhoneNumber()).isEqualTo("9876543211");
  }

  @Test
  void updatesOnlyTheSuppliedParentPhone() {
    apply(
        """
        {"motherPrimaryPhoneNumber":"+91 9876543212"}
        """);

    assertThat(student.getFatherPrimaryPhoneNumber()).isEqualTo("9876543210");
    assertThat(student.getMotherPrimaryPhoneNumber()).isEqualTo("+91 9876543212");
  }

  @ParameterizedTest
  @ValueSource(strings = {"123", "\"invalid\""})
  void rejectsInvalidParentPhones(String value) {
    assertThatThrownBy(() -> apply("{\"fatherPrimaryPhoneNumber\":" + value + "}"))
        .isInstanceOf(BadRequestException.class);
  }

  private void apply(String json) {
    mapper.readValue(json, UpdateStudentRequest.class).applyTo(student);
  }
}
