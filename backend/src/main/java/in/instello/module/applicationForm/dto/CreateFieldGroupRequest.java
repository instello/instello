package in.instello.module.applicationForm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record CreateFieldGroupRequest(
    @Schema(description = "Group name", example = "Student details") @NotBlank @Size(max = 255)
        String name,
    @Schema(description = "Position of the group in the application form", example = "1")
        @NotNull
        @PositiveOrZero
        Integer displayOrder,
    @Schema(
            description = "Optional group description",
            example = "Basic information about the student")
        @Size(max = 2000)
        @Nullable String description) {}
