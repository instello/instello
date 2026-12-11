package in.instello.module.applicationForm.dto;

import in.instello.module.applicationForm.entity.FieldGroup;
import in.instello.module.applicationForm.entity.FieldGroup.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record TombstoneFieldGroupResponse(
    @Schema(description = "Field group ID") String id,
    @Schema(description = "Field group name", example = "Student details") String name,
    @Schema(description = "Field group status", example = "TOMBSTONE") Status status,
    @Schema(description = "When the group was tombstoned") @Nullable Instant tombstonedAt) {

  public static TombstoneFieldGroupResponse from(FieldGroup group) {
    return new TombstoneFieldGroupResponse(
        group.getId(), group.getName(), group.getStatus(), group.getTombstonedAt());
  }
}
