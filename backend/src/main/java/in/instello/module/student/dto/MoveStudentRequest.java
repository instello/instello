package in.instello.module.student.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record MoveStudentRequest(
    @Schema(description = "IDs or USNs of 1 to 50 students in the source class")
        @NotNull
        @Size(min = 1, max = 50)
        List<@NotBlank String> studentIdsOrUsns,
    @Schema(
            description = "Destination class in the same program. Omit to use the source class.",
            example = "section-b")
        @Nullable String targetClassIdOrAlias,
    @Schema(
            description =
                "Destination active batch ID or display label. Omit to leave students unassigned.",
            example = "Batch-A")
        @Nullable String targetBatchIdOrnumIdx) {}
