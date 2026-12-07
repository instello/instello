package in.instello.module.program.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProgramNameRequest(
    @Schema(description = "New program display name", example = "Computer Engineering")
        @NotBlank
        @Size(max = 60)
        String name) {}
