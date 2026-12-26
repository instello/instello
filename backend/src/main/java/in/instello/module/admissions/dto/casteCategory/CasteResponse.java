package in.instello.module.admissions.dto.casteCategory;

import in.instello.module.admissions.entity.AdmissionCasteCategory;
import in.instello.module.admissions.entity.AdmissionCasteCategory.Status;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record CasteResponse(
    String id,
    String category,
    String name,
    @Nullable String subName,
    Status status,
    Instant createdAt,
    Instant updatedAt) {

  public static CasteResponse from(AdmissionCasteCategory caste) {
    return new CasteResponse(
        caste.getId(),
        caste.getCategory(),
        caste.getName(),
        caste.getSubName(),
        caste.getStatus(),
        caste.getCreatedAt(),
        caste.getUpdatedAt());
  }
}
