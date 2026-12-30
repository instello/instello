package in.instello.module.auth.passkey.dto;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record PasskeyResponse(
    String credentialId, String label, @Nullable Instant created, @Nullable Instant lastUsed) {}
