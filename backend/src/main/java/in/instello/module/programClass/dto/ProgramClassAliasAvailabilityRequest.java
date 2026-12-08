package in.instello.module.programClass.dto;

import in.instello.annotations.validations.IdentifierFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProgramClassAliasAvailabilityRequest(
    @Schema(description = "Class alias to check within the program", example = "section-a")
        @NotNull
        @Size(max = 30)
        @IdentifierFormat
        String alias) {}
