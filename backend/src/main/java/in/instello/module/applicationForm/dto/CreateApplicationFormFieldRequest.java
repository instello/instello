package in.instello.module.applicationForm.dto;

import in.instello.module.applicationForm.entity.ApplicationForm.FieldType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record CreateApplicationFormFieldRequest(
    @Schema(description = "Field name shown to applicants", example = "Areas of interest")
        @NotBlank
        @Size(max = 255)
        @Pattern(
            regexp = "[A-Za-z][A-Za-z0-9 /{}&%#@\\x60]*",
            message =
                "Field name must start with an English letter and contain only supported"
                    + " characters")
        String name,
    @Schema(description = "Type of answer the field accepts", example = "MULTI_SELECT") @NotNull
        FieldType type,
    @Schema(description = "Whether the applicant must answer this field", example = "false")
        @NotNull
        Boolean required,
    @Schema(description = "Position of the field within its group", example = "1")
        @NotNull
        @PositiveOrZero
        Integer displayOrder,
    @Schema(description = "Ordered choices for a select field", example = "[\"Music\", \"Coding\"]")
        @Nullable List<@NotBlank @Size(max = 255) String> options) {}
