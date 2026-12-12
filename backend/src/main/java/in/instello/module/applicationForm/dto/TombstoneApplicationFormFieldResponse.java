package in.instello.module.applicationForm.dto;

import in.instello.module.applicationForm.entity.ApplicationForm.Status;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record TombstoneApplicationFormFieldResponse(
    String id, String key, Status status, @Nullable Instant tombstonedAt) {}
