package in.instello.module.fee.dto.FeeCategory;

import in.instello.module.fee.entity.FeeCategory.Type;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record CreateFeeCategoryRequest(
    @NotBlank @Size(max = 120) @Schema(example = "Accommodation") String name,
    @NotNull Type type,
    @Schema(hidden = true) @Nullable Boolean isSystem,
    @Schema(hidden = true) @Nullable String systemCode) {

  @AssertTrue(message = "System fields cannot be supplied when creating a fee category")
  public boolean hasNoSystemFields() {
    return isSystem == null && systemCode == null;
  }
}
