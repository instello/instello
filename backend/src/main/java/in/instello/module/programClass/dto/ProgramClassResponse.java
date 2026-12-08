package in.instello.module.programClass.dto;

import in.instello.module.academicPattern.dto.AcademicStageResponse;
import in.instello.module.programClass.ProgramClass;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

public record ProgramClassResponse(
    String id,
    String institutionId,
    String programId,
    String name,
    String alias,
    @Schema(description = "Academic stage assigned to this class")
        AcademicStageResponse academicStage,
    Instant createdAt,
    Instant updatedAt) {

  public static ProgramClassResponse from(ProgramClass programClass) {
    var stage = programClass.getAcademicStage();
    return new ProgramClassResponse(
        programClass.getId(),
        programClass.getInstitution().getId(),
        programClass.getProgram().getId(),
        programClass.getName(),
        programClass.getAlias(),
        new AcademicStageResponse(
            stage.getId(),
            stage.getName(),
            stage.getAlias(),
            stage.getDescription(),
            stage.getSequenceNumber(),
            stage.getYearNumber(),
            stage.getCreatedAt(),
            stage.getUpdatedAt()),
        programClass.getCreatedAt(),
        programClass.getUpdatedAt());
  }
}
