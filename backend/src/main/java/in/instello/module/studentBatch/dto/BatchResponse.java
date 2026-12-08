package in.instello.module.studentBatch.dto;

import in.instello.module.programClass.ProgramClass;
import in.instello.module.studentBatch.StudentBatch.Status;
import io.swagger.v3.oas.annotations.media.Schema;

public record BatchResponse(
    @Schema(description = "Student batch ID") String id,
    @Schema(description = "Numeric batch index used to render the display name", example = "1")
        int numIdx,
    @Schema(description = "Batch name in the class's display sequence", example = "Batch-A")
        String batchName,
    @Schema(description = "Number of students assigned to the batch", example = "18")
        int memberCount,
    @Schema(description = "Current batch status", example = "ACTIVE") Status status,
    @Schema(description = "Class format for batch labels", example = "ALPHABETICAL")
        ProgramClass.BatchDisplaySequence displaySequence) {}
