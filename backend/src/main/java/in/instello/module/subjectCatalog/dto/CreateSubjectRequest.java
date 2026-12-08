package in.instello.module.subjectCatalog.dto;

import in.instello.annotations.validations.IdentifierFormat;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

public record CreateSubjectRequest(
    @NotNull String name,
    @NotNull String code,
    @NotNull String colorHash,
    @NotNull @IdentifierFormat String alias,
    @Nullable String description) {}
