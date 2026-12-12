package in.instello.module.applicationForm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateFieldGroupDisplayOrderRequest(
    @Schema(description = "New position of the group in the application form", example = "2")
        @NotNull
        @PositiveOrZero
        Integer displayOrder) {}
