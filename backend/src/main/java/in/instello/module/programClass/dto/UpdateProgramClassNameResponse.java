package in.instello.module.programClass.dto;

import in.instello.module.programClass.ProgramClass;

public record UpdateProgramClassNameResponse(String id, String name) {

  public static UpdateProgramClassNameResponse from(ProgramClass programClass) {
    return new UpdateProgramClassNameResponse(programClass.getId(), programClass.getName());
  }
}
