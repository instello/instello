package in.instello.module.intakeAndCategories.dto;

import in.instello.module.intakeAndCategories.entity.AdmissionCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

@Schema(description = "An institution's admission category")
public record AdmissionCategoryResponse(
    @Schema(description = "Admission category ID") String id,
    @Schema(description = "Category name", example = "Management") String name,
    @Schema(description = "Whether the category is archived", example = "false") boolean archived,
    @Schema(description = "When the category was created", example = "2026-12-09T08:00:00Z")
        Instant createdAt,
    @Schema(description = "When the category was last updated", example = "2026-12-09T08:15:00Z")
        @Nullable Instant updatedAt) {

  public static AdmissionCategoryResponse from(AdmissionCategory category) {
    return new AdmissionCategoryResponse(
        category.getId(),
        category.getName(),
        category.isArchive(),
        category.getCreatedAt(),
        category.getUpdatedAt());
  }
}
