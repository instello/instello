package in.instello.module.student.dto;

import in.instello.annotations.validations.IdentifierFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateUsnRequest(
    @Schema(
            description =
                "USN unique within the institution. Use letters, digits, and hyphens, starting and ending with a letter or digit.",
            example = "1AB26CS001")
        @NotNull
        @Size(max = 30)
        @IdentifierFormat
        String usn) {}
