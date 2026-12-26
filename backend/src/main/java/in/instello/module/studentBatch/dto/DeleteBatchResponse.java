package in.instello.module.studentBatch.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record DeleteBatchResponse(
    @Schema(description = "ID of the batch marked as deleted") String batchId,
    @Schema(description = "Numeric index of the deleted batch", example = "1") int numIdx,
    @Schema(description = "Display name of the deleted batch", example = "Batch-A")
        String batchName) {}
