package in.instello.module.fee.dto.FeeTypes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record CreateFeeTypeRequest(
    @NotBlank @Size(max = 120) @Schema(example = "Laboratory Fee") String name,
    @Schema(hidden = true) @Nullable Boolean isSystem,
    @Schema(hidden = true) @Nullable String systemCode) {

  @AssertTrue(message = "System fields cannot be supplied when creating a fee type")
  public boolean hasNoSystemFields() {
    return isSystem == null && systemCode == null;
  }
}
