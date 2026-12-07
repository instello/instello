package in.instello.module.program.dto;

import in.instello.module.program.Program;
import io.swagger.v3.oas.annotations.media.Schema;

public record ProgramArchiveResponse(
    String id,
    String name,
    @Schema(description = "Whether the program is archived after the operation", example = "true")
        Boolean archive) {
  public static ProgramArchiveResponse from(Program program) {
    return new ProgramArchiveResponse(program.getId(), program.getName(), program.isArchive());
  }
}
