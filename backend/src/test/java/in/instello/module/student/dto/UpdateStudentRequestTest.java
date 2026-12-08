package in.instello.module.student.dto;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.module.student.Student;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class UpdateStudentRequestTest {

  private final JsonMapper mapper = JsonMapper.builder().build();
  private final Student student =
      Student.builder()
          .fatherPrimaryPhoneNumber("9876543210")
          .motherPrimaryPhoneNumber("9876543211")
          .build();

  @Test
  void profilePatchLeavesParentPhonesUnchanged() {
    apply(
        """
        {"firstName":"Ananya"}
        """);

    assertThat(student.getFirstName()).isEqualTo("Ananya");
    assertThat(student.getFatherPrimaryPhoneNumber()).isEqualTo("9876543210");
    assertThat(student.getMotherPrimaryPhoneNumber()).isEqualTo("9876543211");
  }

  private void apply(String json) {
    mapper.readValue(json, UpdateStudentRequest.class).applyTo(student);
  }
}
