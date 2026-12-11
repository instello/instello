package in.instello.module.applicationForm.dto;

import in.instello.module.applicationForm.entity.ApplicationForm.FieldType;
import in.instello.module.applicationForm.entity.ApplicationForm.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "An institution's custom application form field")
public record ApplicationFormFieldResponse(
    @Schema(description = "Field ID", example = "field-123") String id,
    @Schema(description = "Stable field key", example = "areas-of-interest") String key,
    @Schema(description = "ID of the group containing the field", example = "group-101")
        String groupId,
    @Schema(description = "Name shown to applicants", example = "Areas of interest") String name,
    @Schema(description = "Type of answer the field accepts", example = "MULTI_SELECT")
        FieldType type,
    @Schema(description = "Whether the applicant must answer this field", example = "false")
        boolean required,
    @Schema(description = "Field lifecycle status", example = "ACTIVE") Status status,
    @Schema(description = "Position of the field within its group", example = "1") int displayOrder,
    @Schema(
            description = "Configured choices in display order",
            example = "[\"Music\", \"Coding\"]")
        List<String> options) {}
