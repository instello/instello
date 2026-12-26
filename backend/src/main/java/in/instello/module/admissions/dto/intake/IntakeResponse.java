package in.instello.module.admissions.dto.intake;

import in.instello.module.admissions.entity.Intake;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Seats and fee assigned to an admission category")
public record IntakeResponse(
    @Schema(description = "Intake ID") String id,
    @Schema(description = "Admission category name", example = "Management") String name,
    @Schema(description = "Seats assigned to this category", example = "30") int seats,
    @Schema(description = "Fee assigned to this category", example = "45000.25") BigDecimal fee) {

  public static IntakeResponse fromIntake(Intake intake) {
    return new IntakeResponse(
        intake.getId(),
        intake.getAdmissionCategory().getName(),
        intake.getSeats(),
        intake.getFee());
  }
}
