package in.instello.module.admission.dto.AdmissionApplication;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckApplicantEmailRequest(
    @Schema(description = "Applicant email to check", example = "applicant@example.edu")
        @NotBlank
        @Email
        @Size(max = 320)
        String email) {}
