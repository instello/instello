package in.instello.module.admissions.dto.entryType;

import in.instello.module.admissions.entity.AdmissionEntryType;
import in.instello.module.admissions.entity.AdmissionEntryType.Status;
import java.time.Instant;

public record AdmissionEntryTypeResponse(
    String id,
    String institutionId,
    String name,
    String academicStageId,
    Status status,
    Instant createdAt,
    Instant updatedAt) {

  public static AdmissionEntryTypeResponse from(AdmissionEntryType entryType) {
    return new AdmissionEntryTypeResponse(
        entryType.getId(),
        entryType.getInstitution().getId(),
        entryType.getName(),
        entryType.getAcademicStage().getId(),
        entryType.getStatus(),
        entryType.getCreatedAt(),
        entryType.getUpdatedAt());
  }
}
