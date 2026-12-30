package in.instello.module.admission.dto.AdmissionApplication;

import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record MarkAdmissionApplicationReviewedRequest(
    @Nullable @Size(max = 2000) String reviewNote) {}
