package in.instello.module.admission.dto.form;

import in.instello.module.admission.entity.ApplicationForm.Status;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record TombstoneApplicationFormFieldResponse(
    String id, String key, Status status, @Nullable Instant tombstonedAt) {}
