package in.instello.module.admission.dto.AdmissionApplication;

import org.jspecify.annotations.Nullable;

public record CheckApplicantEmailResponse(
    boolean available,
    @Nullable String applicationNumber,
    @Nullable String institutionName,
    @Nullable String programName) {}
