package in.instello.module.student.dto;

import in.instello.annotations.validations.IndianMobileNumber;
import in.instello.annotations.validations.NullOrNotBlank;
import in.instello.common.address.dto.UpdateAddressRequest;
import in.instello.common.exceptions.BadRequestException;
import in.instello.module.student.Student;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;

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
    @Nullable @NullOrNotBlank @Size(max = 60) String motherName,
    @Nullable
        @Schema(
            type = "string",
            nullable = true,
            description =
                "Father’s primary phone number. Pass null to clear it or omit it to keep the"
                    + " current value.")
        JsonNode fatherPrimaryPhoneNumber,
    @Schema(
            type = "string",
            nullable = true,
            description =
                "Mother’s primary phone number. Pass null to clear it or omit it to keep the"
                    + " current value.")
        @Nullable JsonNode motherPrimaryPhoneNumber,
    @Nullable @IndianMobileNumber String fatherSecondaryPhoneNumber,
    @Nullable @IndianMobileNumber String motherSecondaryPhoneNumber,
    @Nullable @IndianMobileNumber String primaryPhoneNumber,
    @Nullable @IndianMobileNumber String secondaryPhoneNumber) {

  public String primaryPhoneNumberOr(String currentPhoneNumber) {
    return primaryPhoneNumber != null ? primaryPhoneNumber : currentPhoneNumber;
  }

  public void applyTo(Student student) {
    String fatherPhone = readParentPhone(fatherPrimaryPhoneNumber, "Father’s primary phone number");
    String motherPhone = readParentPhone(motherPrimaryPhoneNumber, "Mother’s primary phone number");

    if (fatherPrimaryPhoneNumber != null) {
      student.setFatherPrimaryPhoneNumber(fatherPhone);
    }
    if (motherPrimaryPhoneNumber != null) {
      student.setMotherPrimaryPhoneNumber(motherPhone);
    }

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
    if (fatherSecondaryPhoneNumber != null) {
      student.setFatherSecondaryPhoneNumber(fatherSecondaryPhoneNumber);
    }
    if (motherSecondaryPhoneNumber != null) {
      student.setMotherSecondaryPhoneNumber(motherSecondaryPhoneNumber);
    }
    if (primaryPhoneNumber != null) {
      student.setPrimaryPhoneNumber(primaryPhoneNumber);
    }
    if (secondaryPhoneNumber != null) {
      student.setSecondaryPhoneNumber(secondaryPhoneNumber);
    }
  }

  private static @Nullable String readParentPhone(@Nullable JsonNode value, String fieldName) {
    if (value == null || value.isNull()) {
      return null;
    }
    if (!value.isString() || !value.stringValue().matches(IndianMobileNumber.REGEXP)) {
      throw new BadRequestException(fieldName + " must be a valid Indian mobile number");
    }
    return value.stringValue();
  }
}
