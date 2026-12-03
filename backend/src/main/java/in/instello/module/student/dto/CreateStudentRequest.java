package in.instello.module.student.dto;

import in.instello.common.address.dto.AddressRequest;
import in.instello.common.address.dto.Create;
import jakarta.validation.GroupSequence;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import jakarta.validation.groups.ConvertGroup;
import jakarta.validation.groups.Default;
import org.jspecify.annotations.Nullable;

public record CreateStudentRequest(
    @NotBlank @Size(max = 30) String usn,
    @NotBlank @Size(max = 60) String firstName,
    @NotBlank @Size(max = 60) String lastName,
    @NotBlank @Email @Size(max = 255) String email,
    @NotNull @Valid @ConvertGroup(to = CompleteAddress.class) AddressRequest address,
    @NotBlank @Size(max = 60) String fatherName,
    @NotBlank @Size(max = 60) String motherName,
    @Nullable
        @Size(max = 15)
        @Pattern(
            regexp = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$",
            message = "Enter a valid Indian mobile number")
        String fatherPrimaryPhoneNumber,
    @Nullable
        @Size(max = 15)
        @Pattern(
            regexp = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$",
            message = "Enter a valid Indian mobile number")
        String fatherSecondaryPhoneNumber,
    @Nullable
        @Size(max = 15)
        @Pattern(
            regexp = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$",
            message = "Enter a valid Indian mobile number")
        String motherPrimaryPhoneNumber,
    @Nullable
        @Size(max = 15)
        @Pattern(
            regexp = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$",
            message = "Enter a valid Indian mobile number")
        String motherSecondaryPhoneNumber,
    @NotBlank
        @Size(max = 15)
        @Pattern(
            regexp = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$",
            message = "Enter a valid Indian mobile number")
        String primaryPhoneNumber,
    @Nullable
        @Size(max = 15)
        @Pattern(
            regexp = "^(?:(?:\\+91|91|0)[ -]?)?[6-9]\\d{9}$",
            message = "Enter a valid Indian mobile number")
        String secondaryPhoneNumber) {

  @GroupSequence({Default.class, Create.class})
  public interface CompleteAddress {}
}
