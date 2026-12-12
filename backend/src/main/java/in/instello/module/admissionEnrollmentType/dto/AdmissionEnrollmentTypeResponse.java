package in.instello.module.admissionEnrollmentType.dto;

import in.instello.module.admissionEnrollmentType.AdmissionEnrollmentType;
import in.instello.module.admissionEnrollmentType.AdmissionEnrollmentType.Status;
import java.time.Instant;

public record AdmissionEnrollmentTypeResponse(
    String id,
    String institutionId,
    String name,
    String academicStageId,
    Status status,
    Instant createdAt,
    Instant updatedAt) {

  public static AdmissionEnrollmentTypeResponse from(AdmissionEnrollmentType enrollmentType) {
    return new AdmissionEnrollmentTypeResponse(
        enrollmentType.getId(),
        enrollmentType.getInstitution().getId(),
        enrollmentType.getName(),
        enrollmentType.getAcademicStage().getId(),
        enrollmentType.getStatus(),
        enrollmentType.getCreatedAt(),
        enrollmentType.getUpdatedAt());
  }
}
