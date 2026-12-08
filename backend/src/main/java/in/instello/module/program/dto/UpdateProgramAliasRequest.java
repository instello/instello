package in.instello.module.program.dto;

import in.instello.annotations.validations.IdentifierFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateProgramAliasRequest(
    @Schema(
            description =
                "New program alias. Use letters, digits, and hyphens, starting and ending with a letter or digit.",
            example = "computer-engineering")
        @NotNull
        @Size(max = 255)
        @IdentifierFormat
        String alias) {}
