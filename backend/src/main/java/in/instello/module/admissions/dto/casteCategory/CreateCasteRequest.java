package in.instello.module.admissions.dto.casteCategory;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record CreateCasteRequest(
    @Schema(description = "Caste category", example = "OBC") @NotBlank @Size(max = 255)
        String category,
    @Schema(description = "Caste name") @NotBlank @Size(max = 255) String name,
    @Schema(description = "Optional subcaste name") @Size(max = 255) @Nullable String subName) {}
