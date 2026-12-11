package in.instello.module.applicationForm.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.instello.module.applicationForm.entity.FieldGroup;
import in.instello.module.applicationForm.entity.FieldGroup.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "The field group ID and the value changed by the operation")
public record UpdateFieldGroupResponse(
    @Schema(description = "Field group ID") String id,
    @Schema(description = "Saved group name", example = "Student information")
        @Nullable String name,
    @Schema(description = "Saved group description") @Nullable String description,
    @Schema(description = "Saved group display order", example = "2")
        @Nullable Integer displayOrder,
    @Schema(description = "Saved group status", example = "TOMBSTONED") @Nullable Status status) {

  public static UpdateFieldGroupResponse forName(FieldGroup group) {
    return new UpdateFieldGroupResponse(
        group.getId(), group.getName(), group.getDescription(), null, null);
  }

  public static UpdateFieldGroupResponse forDisplayOrder(FieldGroup group) {
    return new UpdateFieldGroupResponse(
        group.getId(), group.getName(), null, group.getDisplayOrder(), null);
  }

  public static UpdateFieldGroupResponse forStatus(FieldGroup group) {
    return new UpdateFieldGroupResponse(group.getId(), null, null, null, group.getStatus());
  }
}
