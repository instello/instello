package in.instello.module.academicYear.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CompleteAcademicYearResponse(
    @Schema(description = "Completed academic year ID", example = "a3fc0427d1b244479b98e6e9")
        String id,
    @Schema(description = "Completed academic year label", example = "KS-POLYETCHNIC_2026-27")
        String label,
    @Schema(description = "Year number of the completed year", example = "2026")
        String completedYear,
    @Schema(description = "Year number of the newly active year", example = "2027")
        String activeYear,
    @Schema(description = "Year number of the new upcoming year", example = "2028")
        String upcomingYear) {}
