package in.instello.module.fee.dto.FeeCategory;

import in.instello.module.fee.entity.FeeCategory.Type;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateFeeCategoryRequest(
    @Nullable @Size(max = 120) String name,
    @Nullable Type type,
    @Schema(hidden = true) @Nullable Boolean isSystem,
    @Schema(hidden = true) @Nullable String systemCode) {

  @AssertTrue(message = "Provide a name or type to update")
  public boolean hasUpdate() {
    return name != null || type != null;
  }

  @AssertTrue(message = "System fields cannot be changed")
  public boolean hasNoSystemFields() {
    return isSystem == null && systemCode == null;
  }
}
