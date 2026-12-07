package in.instello.module.subjectBatch.dto;

import in.instello.module.subjectBatch.StudentBatch.Status;
import jakarta.validation.constraints.NotNull;

public record UpdateBatchStatusRequest(@NotNull Status status) {}
