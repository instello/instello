package in.instello.module.institution.dto;

import in.instello.annotations.validations.IdentifierFormat;
import in.instello.module.institution.entity.Institution;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateInstitutionSlugRequest(
    @Schema(
            description = "New institution short url friendly slug",
            example = "mahishmathi-polytechnic")
        @NotNull
        @Size(max = 63)
        @IdentifierFormat
        String slug) {

  public UpdateInstitutionSlugRequest {
    slug = Institution.normalizeSlug(slug);
  }
}
