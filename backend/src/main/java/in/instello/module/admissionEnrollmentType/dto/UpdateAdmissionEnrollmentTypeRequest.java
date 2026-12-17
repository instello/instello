package in.instello.module.admissionEnrollmentType.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateAdmissionEnrollmentTypeRequest(
    @Schema(example = "Lateral entry")
        @Size(max = 200)
        @Pattern(regexp = "(?sU).*\\S.*", message = "Name must not be blank")
        @Nullable String name,
    @Schema(description = "Academic stage ID or alias within the institution's academic pattern")
        @Pattern(regexp = "(?sU).*\\S.*", message = "Academic stage must not be blank")
        @Nullable String academicStageId) {

  @AssertTrue(message = "Provide a name or academic stage to update")
  @JsonIgnore
  @Schema(hidden = true)
  public boolean isUpdateProvided() {
    return name != null || academicStageId != null;
  }
}
