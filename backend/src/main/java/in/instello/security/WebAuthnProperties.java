package in.instello.security;

import java.util.Arrays;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("instello.auth.webauthn")
public record WebAuthnProperties(String rpId, String rpName, String allowedOrigins) {

  public WebAuthnProperties {
    rpId = required(rpId, "WebAuthn relying party ID must be configured");
    rpName = required(rpName, "WebAuthn relying party name must be configured");
    allowedOrigins = required(allowedOrigins, "WebAuthn allowed origins must be configured");
  }

  public String[] allowedOriginValues() {
    String[] origins =
        Arrays.stream(allowedOrigins.split(","))
            .map(String::trim)
            .filter(origin -> !origin.isEmpty())
            .toArray(String[]::new);

    if (origins.length == 0) {
      throw new IllegalArgumentException("At least one WebAuthn allowed origin must be configured");
    }

    return origins;
  }

  private static String required(@Nullable String value, String message) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(message);
    }
    return value;
  }
}
