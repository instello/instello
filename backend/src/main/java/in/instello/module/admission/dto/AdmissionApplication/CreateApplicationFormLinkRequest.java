package in.instello.module.admission.dto.AdmissionApplication;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateApplicationFormLinkRequest(
    @Schema(example = "applicant@example.edu") @NotBlank @Email @Size(max = 320) String email,
    @Schema(example = "REGULAR") @NotBlank @Size(max = 100) String entryType,
    @Schema(example = "management") @NotBlank @Size(max = 100) String admissionCategory,
    @Schema(example = "obc") @NotBlank @Size(max = 100) String admissionCasteCategory) {}
