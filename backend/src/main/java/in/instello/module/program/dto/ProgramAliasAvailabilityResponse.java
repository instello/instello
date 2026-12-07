package in.instello.module.program.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProgramAliasAvailabilityResponse(
    @Schema(description = "Whether the program alias is available", example = "true")
        Boolean available) {}
