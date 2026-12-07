package in.instello.module.subjectBatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record MoveStudentsRequest(
    @NotEmpty List<@NotBlank String> studentIdsOrUsns,
    @NotBlank String targetClassIdOrAlias,
    @NotBlank String targetBatchIdOrLabel) {}
