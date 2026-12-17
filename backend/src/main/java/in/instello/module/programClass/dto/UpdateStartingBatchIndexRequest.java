package in.instello.module.programClass.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateStartingBatchIndexRequest(
    @Schema(description = "First index to use when numbering the class's batches", example = "3")
        @NotNull
        @Positive
        Integer firstBatchNumIdx) {}
