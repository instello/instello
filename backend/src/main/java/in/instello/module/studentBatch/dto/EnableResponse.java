package in.instello.module.studentBatch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record EnableResponse(
    @Schema(description = "IDs of the initial batches created") List<String> batchIds,
    @Schema(description = "Number of initial batches created", example = "3") int batchCount) {}
