package in.instello.module.programClass.dto;

import in.instello.annotations.validations.IdentifierFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProgramClassRequest(
    @Schema(description = "The program class's unique name inside program")
        @NotBlank
        @Size(max = 30)
        String name,
    @Schema(
            description =
                "Class alias, unique within the program. Use letters, digits, and hyphens, starting and ending with a letter or digit.",
            example = "section-a")
        @NotNull
        @Size(max = 30)
        @IdentifierFormat
        String alias,
    @Schema(
            description = "Academic stage ID or alias in the institution’s academic pattern",
            example = "s1")
        @NotBlank
        String academicStage) {}
