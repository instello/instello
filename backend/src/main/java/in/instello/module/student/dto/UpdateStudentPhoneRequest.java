package in.instello.module.student.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.OptBoolean;
import in.instello.annotations.validations.IndianMobileNumber;
import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

public record UpdateStudentPhoneRequest(
    @JsonProperty(isRequired = OptBoolean.TRUE)
        @Schema(
            description = "New phone number. Send null to clear an optional number.",
            requiredMode = Schema.RequiredMode.REQUIRED,
            nullable = true,
            example = "9876543210")
        @IndianMobileNumber
        @Nullable String phoneNumber) {}
