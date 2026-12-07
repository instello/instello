package in.instello.module.programClass.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProgramClassNameRequest(
    @Schema(description = "New class name within the program", example = "Section A")
        @NotBlank
        @Size(max = 30)
        String name) {}
