package in.instello.module.subjectCatalog.dto;

import in.instello.annotations.validations.IdentifierFormat;
import jakarta.validation.constraints.NotNull;

public record SubjectAliasAvailabilityRequest(@NotNull @IdentifierFormat String alias) {}
