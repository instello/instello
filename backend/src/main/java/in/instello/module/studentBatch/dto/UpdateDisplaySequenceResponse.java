package in.instello.module.studentBatch.dto;

import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateDisplaySequenceResponse(
    @Schema(
            description = "Number of batches updated to use the new display sequence",
            example = "3")
        long updatedBatchCount,
    @Schema(description = "Class whose display sequence was updated") ClassDetails programClass,
    @Schema(description = "Saved display sequence", example = "ALPHABETICAL")
        BatchDisplaySequence displaySequence) {

  public record ClassDetails(String id, String name, String alias) {}
}
