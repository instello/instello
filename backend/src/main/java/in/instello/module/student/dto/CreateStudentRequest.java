package in.instello.module.student.dto;

import in.instello.annotations.validations.IdentifierFormat;
import in.instello.annotations.validations.IndianMobileNumber;
import in.instello.common.address.dto.AddressRequest;
import in.instello.common.address.dto.Create;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.GroupSequence;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import jakarta.validation.groups.ConvertGroup;
import jakarta.validation.groups.Default;
import org.jspecify.annotations.Nullable;

public record CreateStudentRequest(
    @Schema(
            description =
                "USN unique within the institution. Use letters, digits, and hyphens, starting and"
                    + " ending with a letter or digit.",
            example = "1AB26CS001")
        @NotNull
        @Size(max = 30)
        @IdentifierFormat
        String usn,
    @Schema(description = "Student’s given name", example = "Ananya") @NotBlank @Size(max = 60)
        String firstName,
    @Schema(description = "Student’s family name", example = "Rao") @NotBlank @Size(max = 60)
        String lastName,
    @Schema(description = "Student’s email address", example = "ananya.rao@example.com")
        @NotBlank
        @Email
        @Size(max = 255)
        String email,
    @Schema(description = "Student’s complete postal address")
        @NotNull
        @Valid
        @ConvertGroup(to = CompleteAddress.class)
        AddressRequest address,
    @NotBlank @Size(max = 60) String fatherName,
    @NotBlank @Size(max = 60) String motherName,
    @Nullable @IndianMobileNumber String fatherPrimaryPhoneNumber,
    @Nullable @IndianMobileNumber String fatherSecondaryPhoneNumber,
    @Nullable @IndianMobileNumber String motherPrimaryPhoneNumber,
    @Nullable @IndianMobileNumber String motherSecondaryPhoneNumber,
    @NotBlank @IndianMobileNumber String primaryPhoneNumber,
    @Nullable @IndianMobileNumber String secondaryPhoneNumber) {

  @GroupSequence({Default.class, Create.class})
  public interface CompleteAddress {}
}
