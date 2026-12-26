package in.instello.module.admissions.dto.category;

import in.instello.module.admissions.entity.AdmissionCategory;
import io.swagger.v3.oas.annotations.media.Schema;

public record AdmissionCategoryArchiveResponse(
    String id,
    String name,
    @Schema(description = "Whether the category is archived after the operation", example = "true")
        boolean archive) {

  public static AdmissionCategoryArchiveResponse from(AdmissionCategory category) {
    return new AdmissionCategoryArchiveResponse(
        category.getId(), category.getName(), category.isArchive());
  }
}
