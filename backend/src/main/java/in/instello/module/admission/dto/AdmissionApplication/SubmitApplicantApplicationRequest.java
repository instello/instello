package in.instello.module.admission.dto.AdmissionApplication;

import com.fasterxml.jackson.annotation.JsonProperty;
import in.instello.common.address.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public record SubmitApplicantApplicationRequest(@NotNull @Valid Answers answers) {

  public record Answers(
      @NotNull @Valid FixedAnswers fixed,
      @NotNull @Size(max = 100) Map<@NotBlank String, Object> custom) {}

  public record FixedAnswers(
      @NotBlank @JsonProperty("student.firstName") String firstName,
      @NotBlank @JsonProperty("student.lastName") String lastName,
      @NotNull
          @PastOrPresent(message = "Date of birth cannot be in the future")
          @JsonProperty("student.dateOfBirth")
          LocalDate dateOfBirth,
      @NotBlank @JsonProperty("student.gender") String gender,
      @NotBlank @JsonProperty("student.primaryPhoneNumber") String primaryPhoneNumber,
      @Nullable @JsonProperty("student.secondaryPhoneNumber") String secondaryPhoneNumber,
      @NotNull @Valid @JsonProperty("student.address") ApplicantAddress address,
      @NotBlank @JsonProperty("father.firstName") String fatherFirstName,
      @NotBlank @JsonProperty("father.lastName") String fatherLastName,
      @Nullable @JsonProperty("father.primaryPhoneNumber") String fatherPrimaryPhoneNumber,
      @Nullable @JsonProperty("father.secondaryPhoneNumber") String fatherSecondaryPhoneNumber,
      @NotBlank @JsonProperty("mother.firstName") String motherFirstName,
      @NotBlank @JsonProperty("mother.lastName") String motherLastName,
      @Nullable @JsonProperty("mother.primaryPhoneNumber") String motherPrimaryPhoneNumber,
      @Nullable @JsonProperty("mother.secondaryPhoneNumber") String motherSecondaryPhoneNumber,
      @Nullable @JsonProperty("student.aadhaarNumber") String aadhaarNumber,
      @Nullable @JsonProperty("student.panNumber") String panNumber,
      @NotNull Boolean hostelRequired,
      @NotNull Boolean transportationRequired) {

    @AssertTrue(message = "At least one parent's primary phone number is required")
    public boolean hasAtLeastOneParentPrimaryPhoneNumber() {
      return hasText(motherPrimaryPhoneNumber) || hasText(fatherPrimaryPhoneNumber);
    }

    @AssertTrue(message = "PAN number has an invalid format")
    public boolean hasValidPanNumber() {
      return panNumber == null
          || panNumber.isBlank()
          || panNumber.strip().matches("(?i)[A-Z]{5}[0-9]{4}[A-Z]");
    }

    @AssertTrue(message = "Aadhaar number must contain exactly twelve digits")
    public boolean hasValidAadhaarNumber() {
      return aadhaarNumber == null
          || aadhaarNumber.isBlank()
          || aadhaarNumber.replaceAll("\\s", "").matches("[0-9]{12}");
    }
  }

  public record ApplicantAddress(
      @NotBlank String addressLine1,
      @Nullable String addressLine2,
      @NotBlank String city,
      @NotBlank String state,
      @NotBlank @Pattern(regexp = "^[0-9]{6}$") String postalCode,
      @Nullable String country) {

    public Address toAddress() {
      return Address.builder()
          .lineOne(addressLine1.strip())
          .lineTwo(addressLine2 == null ? null : addressLine2.strip())
          .city(city.strip())
          .state(state.strip())
          .postalCode(postalCode.strip())
          .country(country == null || country.isBlank() ? Address.DEFAULT_COUNTRY : country.strip())
          .build();
    }
  }

  private static boolean hasText(@Nullable String value) {
    return value != null && !value.isBlank();
  }
}
