package in.instello.module.subjectBatch.dto;

public record MoveStudentsResponse(
    String studentId,
    String usn,
    String sourceBatchId,
    String sourceBatchName,
    String destinationBatchId,
    String destinationBatchName,
    String sourceClassId,
    String sourceClassName,
    String destinationClassId,
    String destinationClassName) {}
