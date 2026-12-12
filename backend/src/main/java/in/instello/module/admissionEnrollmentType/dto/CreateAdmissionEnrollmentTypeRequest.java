package in.instello.module.admissionEnrollmentType.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAdmissionEnrollmentTypeRequest(
    @Schema(example = "Lateral entry") @NotBlank @Size(max = 200) String name,
    @Schema(description = "Academic stage ID or alias within the institution's academic pattern")
        @NotBlank
        String academicStageId) {}
