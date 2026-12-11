package in.instello.module.casteManagement.dto;

import in.instello.module.casteManagement.CasteManagement;
import in.instello.module.casteManagement.CasteManagement.Status;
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

  public static CasteResponse from(CasteManagement caste) {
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
