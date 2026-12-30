package in.instello.module.admission.dto.AdmissionApplication;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record AdmissionApplicationActionResponse(
    @Nullable String id,
    String applicationNumber,
    String status,
    @Nullable String submittedBy,
    @Nullable Instant submittedAt,
    @Nullable Instant reviewedAt,
    @Nullable String program,
    @Nullable String admissionCategory,
    @Nullable String admissionCasteCategory,
    @Nullable String auditEntryId,
    @Nullable Boolean hostelRequired,
    @Nullable Boolean transportationRequired) {}
