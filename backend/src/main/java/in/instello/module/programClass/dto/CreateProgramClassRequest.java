package in.instello.module.programClass.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProgramClassRequest(
    @NotBlank @Size(max = 30) String name,
    @NotBlank String alias,
    @NotBlank String academicStage) {}
