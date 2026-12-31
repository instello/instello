package in.instello.module.fee.dto.FeeCategory;

import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeCategory.Status;
import in.instello.module.fee.entity.FeeCategory.Type;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record FeeCategoryResponse(
    String id,
    String name,
    String key,
    boolean isSystem,
    Type type,
    Status status,
    Instant createdAt,
    String createdBy,
    @Nullable Instant tombstonedAt,
    @Nullable String tombstonedBy) {

  public static FeeCategoryResponse from(FeeCategory category) {
    var tombstonedBy = category.getTombstonedBy();
    return new FeeCategoryResponse(
        category.getId(),
        category.getName(),
        category.getKey(),
        category.isSystem(),
        category.getType(),
        category.getStatus(),
        category.getCreatedAt(),
        category.getCreatedBy().getId(),
        category.getTombstonedAt(),
        tombstonedBy == null ? null : tombstonedBy.getId());
  }
}
