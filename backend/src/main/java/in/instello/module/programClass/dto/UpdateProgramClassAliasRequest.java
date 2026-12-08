package in.instello.module.programClass.dto;

import in.instello.annotations.validations.IdentifierFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateProgramClassAliasRequest(
    @Schema(
            description =
                "New class alias, unique within the program. Use letters, digits, and hyphens, starting and ending with a letter or digit.",
            example = "section-a")
        @NotNull
        @Size(max = 30)
        @IdentifierFormat
        String alias) {}
