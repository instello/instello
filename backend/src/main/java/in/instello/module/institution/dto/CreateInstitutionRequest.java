package in.instello.module.institution.dto;

import in.instello.annotations.validations.IdentifierFormat;
import in.instello.common.address.dto.AddressRequest;
import in.instello.module.institution.entity.Institution;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateInstitutionRequest(
    @Schema(description = "The institution's display name", example = "Mahishmathi Polytechnic")
        @NotBlank
        String name,
    @Schema(description = "The institution's unique code", example = "696")
        @NotNull
        @Size(max = 255)
        @IdentifierFormat
        String code,
    @Schema(description = "The institution's url friendly short name", example = "mpt")
        @NotNull
        @Size(max = 63)
        @IdentifierFormat
        String slug,
    @Schema(description = "The institution's complete address") @NotNull @Valid
        AddressRequest address,
    @Schema(description = "The Academic Pattern `id` adopted by institution")
        @NotNull
        @Valid
        @NotBlank
        String academicPatternId) {

  public CreateInstitutionRequest {
    slug = Institution.normalizeSlug(slug);
  }
}
