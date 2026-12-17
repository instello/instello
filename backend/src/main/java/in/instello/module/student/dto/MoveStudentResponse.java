package in.instello.module.student.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record MoveStudentResponse(
    @Schema(description = "Students moved by the request") List<StudentDetails> students,
    @Schema(description = "ID of the shared source batch, when there is one")
        @Nullable String sourceBatchId,
    @Schema(description = "Name of the shared source batch, when there is one", example = "Batch-A")
        @Nullable String sourceBatchName,
    @Schema(description = "Destination batch ID, if assigned") @Nullable String destinationBatchId,
    @Schema(description = "Destination batch display name, if assigned", example = "Batch-B")
        @Nullable String destinationBatchName,
    @Schema(description = "ID of the class the students moved from") String sourceClassId,
    @Schema(description = "Name of the source class", example = "Section A") String sourceClassName,
    @Schema(description = "ID of the destination class") String destinationClassId,
    @Schema(description = "Name of the destination class", example = "Section B")
        String destinationClassName,
    @Schema(
            description =
                "Original assignment groups when students came from multiple batches or assignment groups")
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        List<SourceBatch> sourceBatches) {

  public record StudentDetails(String id, String usn, String firstName, String lastName) {}

  public record SourceBatch(@Nullable String id, @Nullable String name, List<String> studentIds) {}
}
