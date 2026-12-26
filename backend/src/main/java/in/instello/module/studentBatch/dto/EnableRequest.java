package in.instello.module.studentBatch.dto;

import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EnableRequest(
    @Schema(description = "Set to true to enable batching", example = "true") @NotNull @AssertTrue
        Boolean batchEnabled,
    @Schema(description = "Format used for batch labels", example = "ALPHABETICAL") @NotNull
        BatchDisplaySequence batchDisplaySequence,
    @Schema(description = "Starting index for the initial batches", example = "1")
        @NotNull
        @Positive
        Integer firstBatchNumIdx,
    @Schema(description = "Number of initial batches, from 2 through 60", example = "3")
        @NotNull
        @Min(2)
        @Max(60)
        Integer initialBatchCount) {}
