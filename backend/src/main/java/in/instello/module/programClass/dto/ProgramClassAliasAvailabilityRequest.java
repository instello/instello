package in.instello.module.programClass.dto;

import jakarta.validation.constraints.NotBlank;

public record ProgramClassAliasAvailabilityRequest(@NotBlank String alias) {}
