package in.instello.module.subjectBatch.dto;

import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;
import in.instello.module.subjectBatch.StudentBatch.Status;

public record BatchResponse(
    String id,
    int numIdx,
    String batchName,
    int memberCount,
    Status status,
    BatchDisplaySequence displaySequence) {}
