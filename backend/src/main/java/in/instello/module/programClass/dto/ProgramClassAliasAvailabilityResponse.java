package in.instello.module.programClass.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProgramClassAliasAvailabilityResponse(
    @Schema(
            description = "Whether the class alias is available within the program",
            example = "true")
        boolean available) {}
