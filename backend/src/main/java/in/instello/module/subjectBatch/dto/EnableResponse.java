package in.instello.module.subjectBatch.dto;

import java.util.List;

public record EnableResponse(List<String> batchIds, int batchCount) {}
