package in.instello.module.intakeAndCategories.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateAdmissionCategoryRequest(
    @Schema(description = "New category name", example = "General Merit")
        @NotBlank
        @Pattern(
            regexp = "\\p{javaWhitespace}*[\\p{L}\\p{N} ()-]+\\p{javaWhitespace}*",
            message =
                "Category name must contain only letters, numbers, spaces, hyphens, or parentheses")
        String name) {}
