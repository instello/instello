package in.instello.module.studentBatch.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AssignStudentsResponse(
    @Schema(description = "Number of students assigned by the request", example = "3")
        int assignedStudentCount,
    @Schema(description = "Destination batch after assignment") BatchResponse batch) {}
