package in.instello.module.subjectBatch.dto;

import in.instello.module.programClass.ProgramClass.BatchDisplaySequence;

public record UpdateDisplaySequenceResponse(
    long updatedBatchCount, ClassDetails programClass, BatchDisplaySequence displaySequence) {

  public record ClassDetails(String id, String name, String alias) {}
}
