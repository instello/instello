package in.instello.module.studentBatch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AssignStudentsRequest(
    @Schema(description = "Student IDs or USNs from the class") @NotEmpty
        List<@NotBlank String> studentIdsOrUsns) {}
