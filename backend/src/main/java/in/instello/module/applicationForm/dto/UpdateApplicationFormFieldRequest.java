package in.instello.module.applicationForm.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record UpdateApplicationFormFieldRequest(
    @Schema(
            description = "New field name. Changing the name regenerates the field key.",
            example = "Areas of interest")
        @Size(max = 255)
        @Pattern(
            regexp = "[A-Za-z][A-Za-z0-9 /{}&%#@\\x60]*",
            message =
                "Field name must start with an English letter and contain only supported"
                    + " characters")
        @Nullable String name,
    @Schema(description = "Whether the applicant must answer this field", example = "true")
        @Nullable Boolean required,
    @Schema(description = "Replacement choices in display order. Omit to keep the current choices.")
        @Nullable List<@NotBlank @Size(max = 255) String> options) {

  @AssertTrue(message = "Provide a name, required value, or options to update")
  @JsonIgnore
  @Schema(hidden = true)
  public boolean isUpdateProvided() {
    return name != null || required != null || options != null;
  }
}
