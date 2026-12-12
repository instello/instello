package in.instello.module.applicationForm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ReorderApplicationFormFieldsRequest(
    @Schema(description = "Complete list of active field IDs or keys in their new order") @NotNull
        List<@NotBlank String> fieldIds) {}
