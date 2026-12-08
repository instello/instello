package in.instello.module.programClass.dto;

import in.instello.module.programClass.ProgramClass;

public record CreateProgramClassResponse(String id, String name, String alias) {
  public static CreateProgramClassResponse fromProgramClass(ProgramClass programclass) {
    return new CreateProgramClassResponse(
        programclass.getId(), programclass.getName(), programclass.getAlias());
  }
}
