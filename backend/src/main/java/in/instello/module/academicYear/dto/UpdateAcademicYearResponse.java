package in.instello.module.academicYear.dto;

import in.instello.module.academicYear.AcademicYear;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public record UpdateAcademicYearResponse(
    @Schema(description = "Updated academic year ID", example = "jrba67g1z5z3b3aokbm8c3yu")
        String id,
    @Schema(description = "Saved academic year label", example = "ks-polyetchnic_2027-28")
        String label,
    @Schema(description = "Saved start date", example = "2027-06-01") LocalDate startDate,
    @Schema(description = "Saved end date", example = "2028-05-31") LocalDate endDate,
    @Schema(description = "Academic year lifecycle status", example = "UPCOMING")
        AcademicYear.Status status,
    @Schema(description = "Last update timestamp", example = "2026-12-08T11:24:33Z")
        @Nullable Instant updatedAt) {}
