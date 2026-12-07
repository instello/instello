package in.instello.module.programClass.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateProgramClassAliasRequest(@NotBlank String alias) {}
