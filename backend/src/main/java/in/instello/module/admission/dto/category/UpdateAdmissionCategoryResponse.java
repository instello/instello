package in.instello.module.admission.dto.category;

import in.instello.module.admission.entity.AdmissionCategory;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateAdmissionCategoryResponse(
    @Schema(description = "Admission category ID") String id,
    @Schema(description = "Saved category name", example = "General Merit") String name) {

  public static UpdateAdmissionCategoryResponse from(AdmissionCategory category) {
    return new UpdateAdmissionCategoryResponse(category.getId(), category.getName());
  }
}
