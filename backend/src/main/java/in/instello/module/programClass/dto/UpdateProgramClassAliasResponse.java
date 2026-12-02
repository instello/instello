package in.instello.module.programClass.dto;

import in.instello.module.programClass.ProgramClass;

public record UpdateProgramClassAliasResponse(String id, String alias) {

  public static UpdateProgramClassAliasResponse from(ProgramClass programClass) {

    return new UpdateProgramClassAliasResponse(programClass.getId(), programClass.getAlias());
  }
}
