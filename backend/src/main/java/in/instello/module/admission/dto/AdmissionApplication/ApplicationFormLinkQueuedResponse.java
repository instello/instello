package in.instello.module.admission.dto.AdmissionApplication;

import java.time.Instant;

public record ApplicationFormLinkQueuedResponse(
    String id, String status, String emailStatus, Instant linkExpiresAt) {}
