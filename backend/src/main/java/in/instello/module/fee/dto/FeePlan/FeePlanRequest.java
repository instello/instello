package in.instello.module.fee.dto.FeePlan;

import in.instello.annotations.validations.IdentifierFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public final class FeePlanRequest {

  private FeePlanRequest() {}

  public record CreatePlan(
      @NotBlank @Size(max = 120) String name,
      @Nullable String description,
      @Schema(description = "Fee category ID or key")
          @NotBlank
          @Pattern(
              regexp = "(?:[a-z0-9]{24}|[a-z0-9]+(?:-[a-z0-9]+)*)",
              message = "Fee category must be supplied by ID or key")
          String feeCategory,
      @Schema(description = "Program ID or alias")
          @Nullable
          @Size(max = 255)
          @IdentifierFormat
          String program,
      @Schema(description = "Academic year ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Academic year must be supplied by ID")
          String academicYear,
      @Schema(description = "Academic stage ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Academic stage must be supplied by ID")
          String academicStage,
      @Schema(description = "Admission entry type ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Entry type must be supplied by ID")
          String entryType,
      @Schema(description = "Admission category ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Admission category must be supplied by ID")
          String admissionCategory,
      @Schema(description = "Admission caste category ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Caste category must be supplied by ID")
          String casteCategory) {}

  public record UpdatePlan(
      @Schema(description = "Fee category ID or key")
          @NotBlank
          @Pattern(
              regexp = "(?:[a-z0-9]{24}|[a-z0-9]+(?:-[a-z0-9]+)*)",
              message = "Fee category must be supplied by ID or key")
          String feeCategory,
      @Schema(description = "Program ID or alias")
          @Nullable
          @Size(max = 255)
          @IdentifierFormat
          String program,
      @Schema(description = "Academic year ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Academic year must be supplied by ID")
          String academicYear,
      @Schema(description = "Academic stage ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Academic stage must be supplied by ID")
          String academicStage,
      @Schema(description = "Admission entry type ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Entry type must be supplied by ID")
          String entryType,
      @Schema(description = "Admission category ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Admission category must be supplied by ID")
          String admissionCategory,
      @Schema(description = "Admission caste category ID")
          @Nullable
          @Pattern(regexp = "[a-z0-9]{24}", message = "Caste category must be supplied by ID")
          String casteCategory) {}

  public record UpdatePlanNameAndDescription(
      @NotBlank @Size(max = 120) String name, @Nullable String description) {}

  public record AddComponent(
      @Schema(description = "Fee type ID or key")
          @NotBlank
          @Pattern(
              regexp = "(?:[a-z0-9]{24}|[a-z0-9]+(?:-[a-z0-9]+)*)",
              message = "Fee type must be supplied by ID or key")
          String feeType,
      @NotNull @DecimalMin(value = "0.00", inclusive = true) @Digits(integer = 10, fraction = 2)
          BigDecimal amount,
      @PositiveOrZero int displayOrder) {}

  public record UpdateComponentAmount(
      @NotNull @DecimalMin(value = "0.00", inclusive = true) @Digits(integer = 10, fraction = 2)
          BigDecimal amount,
      @NotBlank String updateRemarks) {}
}
