package in.instello.module.student.dto;

import in.instello.common.address.Address;
import in.instello.common.address.dto.AddressRequest;
import in.instello.common.address.dto.Patch;
import in.instello.common.exceptions.BadRequestException;
import in.instello.module.student.Student;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.ConvertGroup;
import jakarta.validation.groups.Default;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;

public record UpdateStudentRequest(
    @Nullable
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class})
        @Size(
            max = 60,
            groups = {Default.class, Patch.class})
        String firstName,
    @Nullable
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class})
        @Size(
            max = 60,
            groups = {Default.class, Patch.class})
        String lastName,
    @Nullable @Valid @ConvertGroup(from = Patch.class, to = Default.class) AddressRequest address,
    @Nullable
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class})
        @Size(
            max = 60,
            groups = {Default.class, Patch.class})
        String fatherName,
    @Nullable
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class})
        @Size(
            max = 60,
            groups = {Default.class, Patch.class})
        String motherName,
    @Nullable @Schema(type = "string", nullable = true) JsonNode fatherPrimaryPhoneNumber,
    @Nullable
        @Size(
            max = 15,
            groups = {Default.class, Patch.class})
        @Pattern(
            regexp = MOBILE_NUMBER,
            groups = {Default.class, Patch.class},
            message = "Enter a valid Indian mobile number")
        String fatherSecondaryPhoneNumber,
    @Nullable @Schema(type = "string", nullable = true) JsonNode motherPrimaryPhoneNumber,
    @Nullable
        @Size(
            max = 15,
            groups = {Default.class, Patch.class})
        @Pattern(
            regexp = MOBILE_NUMBER,
            groups = {Default.class, Patch.class},
            message = "Enter a valid Indian mobile number")
        String motherSecondaryPhoneNumber,
    @Nullable
        @Size(
            max = 15,
            groups = {Default.class, Patch.class})
        @Pattern(
            regexp = MOBILE_NUMBER,
            groups = {Default.class, Patch.class},
            message = "Enter a valid Indian mobile number")
        String primaryPhoneNumber,
    @Nullable
        @Size(
            max = 15,
            groups = {Default.class, Patch.class})
        @Pattern(
            regexp = MOBILE_NUMBER,
            groups = {Default.class, Patch.class},
            message = "Enter a valid Indian mobile number")
        String secondaryPhoneNumber,
    @Nullable
        @Pattern(
            regexp = "(?s).*\\S.*",
            groups = {Default.class, Patch.class})
        @Size(
            max = 255,
            groups = {Default.class, Patch.class})
        String profilePhoto) {

  private static final String MOBILE_NUMBER = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$";

  public String primaryPhoneNumberOr(String currentPhoneNumber) {
    return primaryPhoneNumber != null ? primaryPhoneNumber : currentPhoneNumber;
  }

  public void applyTo(Student student) {
    String fatherPhone = readParentPhone(fatherPrimaryPhoneNumber, "Father's primary phone number");
    String motherPhone = readParentPhone(motherPrimaryPhoneNumber, "Mother's primary phone number");

    if (address != null) {
      applyAddress(student.getAddress(), address);
    }
    if (fatherPrimaryPhoneNumber != null) {
      student.setFatherPrimaryPhoneNumber(fatherPhone);
    }
    if (motherPrimaryPhoneNumber != null) {
      student.setMotherPrimaryPhoneNumber(motherPhone);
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
    if (profilePhoto != null) {
      student.setProfilePhoto(profilePhoto);
    }
  }

  private static @Nullable String readParentPhone(@Nullable JsonNode input, String fieldName) {
    if (input == null || input.isNull()) {
      return null;
    }
    if (!input.isString()) {
      throw new BadRequestException(fieldName + " must be a string");
    }
    String phone = input.stringValue();
    if (phone.length() > 15 || !phone.matches(MOBILE_NUMBER)) {
      throw new BadRequestException(fieldName + " must be a valid Indian mobile number");
    }
    return phone;
  }

  private static void applyAddress(Address current, AddressRequest patch) {
    if (patch.lineOne() != null) {
      current.setLineOne(patch.lineOne());
    }
    if (patch.lineTwo() != null) {
      current.setLineTwo(patch.lineTwo());
    }
    if (patch.city() != null) {
      current.setCity(patch.city());
    }
    if (patch.state() != null) {
      current.setState(patch.state());
    }
    if (patch.postalCode() != null) {
      current.setPostalCode(patch.postalCode());
    }
  }
}
