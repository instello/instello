package in.instello.module.program.dto;

import in.instello.annotations.validations.IdentifierFormat;
import jakarta.validation.constraints.NotNull;

public record ProgramAliasAvailabilityRequest(@NotNull @IdentifierFormat String alias) {}
