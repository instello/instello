package in.instello.module.subjectBatch.dto;

import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EnableRequest(
    @NotNull @AssertTrue Boolean batchEnabled,
    @NotNull BatchDisplaySequence batchDisplaySequence,
    @NotNull @Positive Integer firstBatchNumIdx,
    @NotNull @Min(2) @Max(60) Integer initialBatchCount) {}
