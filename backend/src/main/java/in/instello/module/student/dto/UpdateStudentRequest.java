package in.instello.module.student.dto;

import in.instello.annotations.validations.NullOrNotBlank;
import in.instello.common.address.dto.UpdateAddressRequest;
import in.instello.module.student.Student;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateStudentRequest(
    @Nullable @NullOrNotBlank @Size(max = 60) String firstName,
    @Nullable @NullOrNotBlank @Size(max = 60) String lastName,
    @Schema(
            description =
                "Postal address fields to update. Omitted fields keep their current values.")
        @Nullable
        @Valid
        UpdateAddressRequest address,
    @Nullable @NullOrNotBlank @Size(max = 60) String fatherName,
    @Nullable @NullOrNotBlank @Size(max = 60) String motherName) {

  public void applyTo(Student student) {
    if (address != null) {
      address.applyTo(student.getAddress());
    }

    if (firstName != null) {
      student.setFirstName(firstName);
    }

    if (lastName != null) {
      student.setLastName(lastName);
    }
    if (fatherName != null) {
      student.setFatherName(fatherName);
    }
    if (motherName != null) {
      student.setMotherName(motherName);
    }
  }
}
