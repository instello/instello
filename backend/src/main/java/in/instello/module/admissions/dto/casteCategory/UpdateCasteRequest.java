package in.instello.module.admissions.dto.casteCategory;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateCasteRequest(
    @Schema(description = "New caste category")
        @Size(max = 255)
        @Pattern(regexp = "(?sU).*\\S.*", message = "Category must not be blank")
        @Nullable String category,
    @Schema(description = "New caste name")
        @Size(max = 255)
        @Pattern(regexp = "(?sU).*\\S.*", message = "Name must not be blank")
        @Nullable String name,
    @Schema(description = "New subcaste name. Supply an empty string to clear it.") @Size(max = 255)
        @Nullable String subName) {

  @AssertTrue(message = "Provide a category, name, or subName to update")
  @JsonIgnore
  @Schema(hidden = true)
  public boolean isUpdateProvided() {
    return category != null || name != null || subName != null;
  }
}
