package in.instello.module.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUsnRequest(@NotBlank @Size(max = 30) String usn) {}
