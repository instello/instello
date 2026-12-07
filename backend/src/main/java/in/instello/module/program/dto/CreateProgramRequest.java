package in.instello.module.program.dto;

import in.instello.annotations.validations.IdentifierFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateProgramRequest(
    @NotBlank String name, @NotNull @IdentifierFormat String alias) {}
