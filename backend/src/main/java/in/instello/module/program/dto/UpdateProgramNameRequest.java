package in.instello.module.program.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProgramNameRequest(@NotBlank @Size(max = 60) String name) {}
