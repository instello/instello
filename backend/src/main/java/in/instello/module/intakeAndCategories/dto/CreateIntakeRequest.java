package in.instello.module.intakeAndCategories.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateIntakeRequest(
    @Schema(description = "ID of the admission category assigned to the intake") @NotBlank
        String admissionCategoryId,
    @Schema(description = "Seats configured for the intake", example = "120") @NotNull @Positive
        Integer seats,
    @Schema(
            description = "Non-negative fee amount with up to two decimal places",
            example = "45000.25")
        @NotNull
        @PositiveOrZero
        @Digits(integer = 10, fraction = 2)
        BigDecimal fee) {}
