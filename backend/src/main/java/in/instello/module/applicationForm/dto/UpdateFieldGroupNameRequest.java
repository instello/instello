package in.instello.module.applicationForm.dto;

import in.instello.annotations.validations.NullOrNotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record UpdateFieldGroupNameRequest(
    @Schema(description = "New group name", example = "Student information")
        @NullOrNotBlank
        @Pattern(regexp = "[A-Za-z ]+", message = "Group name may contain only letters and spaces")
        @Size(max = 255)
        @Nullable String name,
    @Schema(
            description =
                "New description. Omit it to keep the current description or send a blank value to"
                    + " clear it.")
        @Size(max = 2000)
        @Nullable String description) {}
