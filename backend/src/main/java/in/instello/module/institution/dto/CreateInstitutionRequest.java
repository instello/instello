package in.instello.module.institution.dto;

import in.instello.common.address.dto.AddressRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInstitutionRequest(
    @NotBlank String name,
    @NotBlank String code,
    @NotBlank String slug,
    @NotNull @Valid AddressRequest address,
    @NotBlank String academicPatternId) {}
