package in.instello.module.applicationForm.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.instello.module.applicationForm.entity.FieldGroup;
import in.instello.module.applicationForm.entity.FieldGroup.Status;
import in.instello.module.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

@Schema(description = "An institution's admission application field group")
public record FieldGroupResponse(
    @Schema(description = "Field group ID") String id,
    @Schema(description = "Stable group key", example = "student-details") String key,
    @Schema(description = "Group name", example = "Student details") String name,
    @Schema(description = "Optional group description") @Nullable String description,
    @Schema(description = "Position of the group in the application form", example = "1")
        int displayOrder,
    @Schema(description = "Group lifecycle status", example = "ACTIVE") Status status,
    @Schema(description = "When the group was created") Instant createdAt,
    @Schema(description = "When the group was last updated") @Nullable Instant updatedAt,
    @Schema(description = "When the group was tombstoned") @Nullable Instant tombstonedAt,
    @Schema(description = "ID of the user who tombstoned the group") @Nullable String tombstonedBy,
    @Schema(description = "Profile name of the user who tombstoned the group, shown on detail only")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Nullable String tombstonedByName) {

  public static FieldGroupResponse from(FieldGroup group) {
    return from(group, null);
  }

  public static FieldGroupResponse from(FieldGroup group, @Nullable String tombstonedByName) {
    User actor = group.getTombstonedBy();
    return new FieldGroupResponse(
        group.getId(),
        group.getKey(),
        group.getName(),
        group.getDescription(),
        group.getDisplayOrder(),
        group.getStatus(),
        group.getCreatedAt(),
        group.getUpdatedAt(),
        group.getTombstonedAt(),
        actor == null ? null : actor.getId(),
        tombstonedByName);
  }
}
