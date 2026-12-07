package in.instello.module.subjectBatch.dto;

import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;
import jakarta.validation.constraints.NotNull;

public record UpdateDisplaySequenceRequest(@NotNull BatchDisplaySequence displaySequence) {}
