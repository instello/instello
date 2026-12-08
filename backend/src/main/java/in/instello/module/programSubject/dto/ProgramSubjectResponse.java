package in.instello.module.programSubject.dto;

import in.instello.module.programSubject.entity.ProgramSubject;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record ProgramSubjectResponse(
    String id,
    String subjectName,
    String subjectCode,
    String subjectTypeName,
    @Nullable String description,
    Boolean archive,
    Instant createdAt,
    @Nullable Instant updatedAt) {

  public static ProgramSubjectResponse from(ProgramSubject programSubject) {
    return new ProgramSubjectResponse(
        programSubject.getId(),
        programSubject.getSubject().getName(),
        programSubject.getSubject().getCode(),
        programSubject.getSubjectType().getName(),
        programSubject.getDescription(),
        programSubject.isArchive(),
        programSubject.getCreatedAt(),
        programSubject.getUpdatedAt());
  }
}
