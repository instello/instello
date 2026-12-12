package in.instello.module.programClass.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateStartingBatchIndexResponse(
    @Schema(description = "ID of the class whose batch indexes were updated") String classId,
    @Schema(description = "Saved first batch index", example = "3") int firstBatchNumIdx,
    @Schema(description = "Number of existing batches whose index changed", example = "2")
        int renumberedBatchCount) {}
