package in.instello.module.studentBatch.dto;

import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateDisplaySequenceRequest(
    @Schema(description = "Format used to render batch indexes", example = "ALPHABETICAL") @NotNull
        BatchDisplaySequence displaySequence) {}
