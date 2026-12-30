package in.instello.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("instello.auth.application-lock")
public record ApplicationLockProperties(Duration inactivityTimeout) {

  public ApplicationLockProperties {
    if (inactivityTimeout == null || inactivityTimeout.isZero() || inactivityTimeout.isNegative()) {
      throw new IllegalArgumentException("Application lock inactivity timeout must be positive");
    }
  }
}
