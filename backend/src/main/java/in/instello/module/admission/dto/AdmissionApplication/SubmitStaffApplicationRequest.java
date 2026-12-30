package in.instello.module.admission.dto.AdmissionApplication;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record SubmitStaffApplicationRequest(
    @NotBlank @Email @Size(max = 320) String email,
    @NotBlank String entryType,
    @NotBlank String admissionCasteCategory,
    @NotBlank String admissionCategory,
    @NotNull @Valid SubmitApplicantApplicationRequest.Answers answers,
    @Schema(description = "User ID of the staff member counselling the applicant")
        @Nullable String counselledBy) {}
