package in.instello.module.academicYear.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public record UpdateAcademicYearRequest(
    @Schema(
            description =
                "New label using ASCII letters, digits, hyphens, and underscores. Stored in lowercase.",
            example = "ks-polyetchnic_2027-28")
        @Size(max = 255)
        @Pattern(
            regexp = "[A-Za-z0-9_-]+",
            message = "must contain only letters, digits, hyphens, and underscores")
        @Nullable String label,
    @Schema(
            description = "New start date in dd-MM-yyyy format",
            type = "string",
            format = "dd-MM-yyyy",
            example = "01-06-2027")
        @Nullable
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate startDate,
    @Schema(
            description = "New end date in dd-MM-yyyy format",
            type = "string",
            format = "dd-MM-yyyy",
            example = "31-05-2028")
        @Nullable
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate endDate) {}
