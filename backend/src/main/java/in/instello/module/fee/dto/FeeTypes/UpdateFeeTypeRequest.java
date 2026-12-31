package in.instello.module.fee.dto.FeeTypes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateFeeTypeRequest(
    @NotBlank @Size(max = 120) @Schema(example = "Annual Tuition") String name,
    @Schema(hidden = true) @Nullable Boolean isSystem,
    @Schema(hidden = true) @Nullable String systemCode) {

  @AssertTrue(message = "System fields cannot be changed")
  public boolean hasNoProtectedChanges() {
    return isSystem == null && systemCode == null;
  }
}
