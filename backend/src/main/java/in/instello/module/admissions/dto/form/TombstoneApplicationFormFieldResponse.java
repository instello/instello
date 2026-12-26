package in.instello.module.admissions.dto.form;

import in.instello.module.admissions.entity.ApplicationForm.Status;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record TombstoneApplicationFormFieldResponse(
    String id, String key, Status status, @Nullable Instant tombstonedAt) {}
