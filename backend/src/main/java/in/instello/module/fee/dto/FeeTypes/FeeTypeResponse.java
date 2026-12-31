package in.instello.module.fee.dto.FeeTypes;

import in.instello.module.fee.entity.FeeType;
import in.instello.module.fee.entity.FeeType.Status;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record FeeTypeResponse(
    String id,
    String name,
    String key,
    boolean isSystem,
    @Nullable String systemCode,
    Status status,
    Instant createdAt,
    String createdBy,
    @Nullable Instant tombstonedAt,
    @Nullable String tombstonedBy) {

  public static FeeTypeResponse from(FeeType feeType) {
    var tombstonedBy = feeType.getTombstonedBy();
    return new FeeTypeResponse(
        feeType.getId(),
        feeType.getName(),
        feeType.getKey(),
        feeType.isSystem(),
        feeType.getSystemCode(),
        feeType.getStatus(),
        feeType.getCreatedAt(),
        feeType.getCreatedBy().getId(),
        feeType.getTombstonedAt(),
        tombstonedBy == null ? null : tombstonedBy.getId());
  }
}
