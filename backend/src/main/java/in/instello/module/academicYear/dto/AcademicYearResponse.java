package in.instello.module.academicYear.dto;

import in.instello.module.academicYear.AcademicYear;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public record AcademicYearResponse(
    @Schema(description = "Academic year ID", example = "jrba67g1z5z3b3aokbm8c3yu") String id,
    @Schema(description = "Owning institution ID", example = "larctxreu2q5cy6a7maueidl")
        String institutionId,
    @Schema(description = "Calendar year in which the academic year starts", example = "2027")
        int academicYear,
    @Schema(description = "Editable display label", example = "KS-POLYETCHNIC_2027-28")
        String label,
    @Schema(description = "Academic year lifecycle status", example = "UPCOMING")
        AcademicYear.Status status,
    @Schema(description = "First day of the academic year", example = "2027-06-01")
        LocalDate startDate,
    @Schema(description = "Last day of the academic year", example = "2028-05-31")
        LocalDate endDate,
    @Schema(description = "Creation timestamp", example = "2026-12-08T11:24:33Z") Instant createdAt,
    @Schema(description = "Last update timestamp", example = "2026-12-08T11:24:33Z")
        @Nullable Instant updatedAt) {

  public static AcademicYearResponse from(AcademicYear academicYear) {
    return new AcademicYearResponse(
        academicYear.getId(),
        academicYear.getInstitution().getId(),
        academicYear.getAcademicYear(),
        academicYear.getLabel(),
        academicYear.getStatus(),
        academicYear.getStartDate(),
        academicYear.getEndDate(),
        academicYear.getCreatedAt(),
        academicYear.getUpdatedAt());
  }
}
