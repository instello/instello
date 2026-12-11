package in.instello.module.intakeAndCategories.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

@Schema(description = "Provide seats, fee, or both")
public record UpdateIntakeRequest(
    @Schema(description = "Seats assigned to the category", example = "30") @Positive
        @Nullable Integer seats,
    @Schema(
            description = "Non-negative fee amount with up to two decimal places",
            example = "45000.25")
        @PositiveOrZero
        @Digits(integer = 10, fraction = 2)
        @Nullable BigDecimal fee) {

  @AssertTrue(message = "Provide seats, fee, or both")
  @JsonIgnore
  @Schema(hidden = true)
  public boolean isUpdateProvided() {
    return seats != null || fee != null;
  }
}
