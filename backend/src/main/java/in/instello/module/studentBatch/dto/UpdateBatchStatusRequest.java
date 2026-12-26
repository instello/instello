package in.instello.module.studentBatch.dto;

import in.instello.module.studentBatch.StudentBatch.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateBatchStatusRequest(
    @Schema(
            description = "New status. TOMBSTONE requires an empty batch.",
            example = "DELETION_PENDING")
        @NotNull
        Status status) {}
