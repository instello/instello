package in.instello.module.intakeAndCategories.dto;

import in.instello.module.intakeAndCategories.entity.AdmissionCategory;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateAdmissionCategoryResponse(
    @Schema(description = "Admission category ID") String id,
    @Schema(description = "Saved category name", example = "General Merit") String name) {

  public static UpdateAdmissionCategoryResponse from(AdmissionCategory category) {
    return new UpdateAdmissionCategoryResponse(category.getId(), category.getName());
  }
}
