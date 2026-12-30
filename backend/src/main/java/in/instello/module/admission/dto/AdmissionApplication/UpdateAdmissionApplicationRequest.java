package in.instello.module.admission.dto.AdmissionApplication;

import com.fasterxml.jackson.annotation.JsonProperty;
import in.instello.common.exceptions.BadRequestException;
import in.instello.module.admission.dto.AdmissionApplication.SubmitApplicantApplicationRequest.ApplicantAddress;
import in.instello.module.admission.entity.AdmissionApplication;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public record UpdateAdmissionApplicationRequest(
    @Nullable @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 64)
        String program,
    @Nullable @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 64)
        String academicYear,
    @Nullable @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 64)
        String entryType,
    @Nullable @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 64)
        String admissionCategory,
    @Nullable @Size(max = 64) String admissionCasteCategory,
    @Nullable @Valid Answers answers,
    @Nullable String counselledBy,
    @NotBlank @Size(max = 2000) String updateReason,
    @Nullable @Size(max = 160) String remarks) {

  public record Answers(
      @Nullable @Valid FixedAnswers fixed,
      @Schema(description = "Custom answers keyed by stable application form field key")
          @Nullable
          @Size(max = 100)
          Map<@NotBlank String, Object> custom) {}

  public record FixedAnswers(
      @Nullable
          @Email
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 320)
          String email,
      @Nullable
          @JsonProperty("student.firstName")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 120)
          String firstName,
      @Nullable
          @JsonProperty("student.lastName")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 120)
          String lastName,
      @Nullable
          @PastOrPresent(message = "Date of birth cannot be in the future")
          @JsonProperty("student.dateOfBirth")
          LocalDate dateOfBirth,
      @Nullable
          @JsonProperty("student.gender")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 30)
          String gender,
      @Nullable
          @JsonProperty("student.primaryPhoneNumber")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 40)
          String primaryPhoneNumber,
      @Nullable @Size(max = 40) @JsonProperty("student.secondaryPhoneNumber")
          String secondaryPhoneNumber,
      @Nullable @Valid @JsonProperty("student.address") ApplicantAddress address,
      @Nullable
          @JsonProperty("father.firstName")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 120)
          String fatherFirstName,
      @Nullable
          @JsonProperty("father.lastName")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 120)
          String fatherLastName,
      @Nullable @Size(max = 40) @JsonProperty("father.primaryPhoneNumber")
          String fatherPrimaryPhoneNumber,
      @Nullable @Size(max = 40) @JsonProperty("father.secondaryPhoneNumber")
          String fatherSecondaryPhoneNumber,
      @Nullable
          @JsonProperty("mother.firstName")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 120)
          String motherFirstName,
      @Nullable
          @JsonProperty("mother.lastName")
          @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
          @Size(max = 120)
          String motherLastName,
      @Nullable @Size(max = 40) @JsonProperty("mother.primaryPhoneNumber")
          String motherPrimaryPhoneNumber,
      @Nullable @Size(max = 40) @JsonProperty("mother.secondaryPhoneNumber")
          String motherSecondaryPhoneNumber,
      @Nullable @JsonProperty("student.aadhaarNumber") String aadhaarNumber,
      @Nullable @JsonProperty("student.panNumber") String panNumber,
      @Nullable Boolean hostelRequired,
      @Nullable Boolean transportationRequired) {

    private boolean hasAnyValue() {
      return email != null
          || firstName != null
          || lastName != null
          || dateOfBirth != null
          || gender != null
          || primaryPhoneNumber != null
          || secondaryPhoneNumber != null
          || address != null
          || fatherFirstName != null
          || fatherLastName != null
          || fatherPrimaryPhoneNumber != null
          || fatherSecondaryPhoneNumber != null
          || motherFirstName != null
          || motherLastName != null
          || motherPrimaryPhoneNumber != null
          || motherSecondaryPhoneNumber != null
          || aadhaarNumber != null
          || panNumber != null
          || hostelRequired != null
          || transportationRequired != null;
    }

    private void applyTo(AdmissionApplication application) {
      if (firstName != null) {
        application.setFirstName(firstName.strip());
      }
      if (lastName != null) {
        application.setLastName(lastName.strip());
      }
      if (dateOfBirth != null) {
        application.setDateOfBirth(dateOfBirth);
      }
      if (gender != null) {
        application.setGender(gender.strip());
      }
      if (primaryPhoneNumber != null) {
        application.setPrimaryPhone(primaryPhoneNumber.strip());
      }
      if (secondaryPhoneNumber != null) {
        application.setSecondaryPhone(blankToNull(secondaryPhoneNumber));
      }
      if (fatherFirstName != null) {
        application.setFatherFirstName(fatherFirstName.strip());
      }
      if (fatherLastName != null) {
        application.setFatherLastName(fatherLastName.strip());
      }
      if (fatherPrimaryPhoneNumber != null) {
        application.setFatherPrimaryPhone(blankToNull(fatherPrimaryPhoneNumber));
      }
      if (fatherSecondaryPhoneNumber != null) {
        application.setFatherSecondaryPhone(blankToNull(fatherSecondaryPhoneNumber));
      }
      if (motherFirstName != null) {
        application.setMotherFirstName(motherFirstName.strip());
      }
      if (motherLastName != null) {
        application.setMotherLastName(motherLastName.strip());
      }
      if (motherPrimaryPhoneNumber != null) {
        application.setMotherPrimaryPhone(blankToNull(motherPrimaryPhoneNumber));
      }
      if (motherSecondaryPhoneNumber != null) {
        application.setMotherSecondaryPhone(blankToNull(motherSecondaryPhoneNumber));
      }
      if (address != null) {
        application.setAddress(address.toAddress());
      }
      if (aadhaarNumber != null) {
        String normalizedAadhaarNumber = aadhaarNumber.replaceAll("\\s", "");
        application.setAadhaarNumber(
            normalizedAadhaarNumber.isEmpty() ? null : normalizedAadhaarNumber);
      }
      if (panNumber != null) {
        String normalizedPanNumber = panNumber.strip().toUpperCase(Locale.ROOT);
        application.setPanNumber(normalizedPanNumber.isEmpty() ? null : normalizedPanNumber);
      }
      if (hostelRequired != null) {
        application.setHostelRequired(hostelRequired);
      }
      if (transportationRequired != null) {
        application.setTransportationRequired(transportationRequired);
      }
    }
  }

  @AssertTrue(message = "Provide at least one application field to update")
  public boolean hasApplicationFieldToUpdate() {
    return program != null
        || academicYear != null
        || entryType != null
        || admissionCategory != null
        || admissionCasteCategory != null
        || (answers != null
            && ((answers.fixed() != null && answers.fixed().hasAnyValue())
                || answers.custom() != null))
        || counselledBy != null
        || remarks != null;
  }

  public void applyTo(AdmissionApplication application) {
    if (answers != null && answers.fixed() != null) {
      answers.fixed().applyTo(application);
    }
    application.setUpdateReason(updateReason.strip());
    if (remarks != null) {
      application.setRemarks(blankToNull(remarks));
    }
    if (!hasText(application.getFatherPrimaryPhone())
        && !hasText(application.getMotherPrimaryPhone())) {
      throw new BadRequestException("At least one parent's primary phone number is required");
    }
  }

  @AssertTrue(message = "PAN number has an invalid format")
  public boolean hasValidPanNumber() {
    return answers == null
        || answers.fixed() == null
        || answers.fixed().panNumber() == null
        || answers.fixed().panNumber().isBlank()
        || answers.fixed().panNumber().strip().matches("(?i)[A-Z]{5}[0-9]{4}[A-Z]");
  }

  @AssertTrue(message = "Aadhaar number must contain exactly twelve digits")
  public boolean hasValidAadhaarNumber() {
    return answers == null
        || answers.fixed() == null
        || answers.fixed().aadhaarNumber() == null
        || answers.fixed().aadhaarNumber().isBlank()
        || answers.fixed().aadhaarNumber().replaceAll("\\s", "").matches("[0-9]{12}");
  }

  private static @Nullable String blankToNull(@Nullable String value) {
    if (value == null) {
      return null;
    }
    String strippedValue = value.strip();
    return strippedValue.isEmpty() ? null : strippedValue;
  }

  private static boolean hasText(@Nullable String value) {
    return value != null && !value.isBlank();
  }
}
