package in.instello.module.admission.dto.AdmissionApplication;

import java.time.Instant;

public record MarkAdmissionApplicationReviewedResponse(
    String applicationNumber, String status, Instant reviewedAt) {}
