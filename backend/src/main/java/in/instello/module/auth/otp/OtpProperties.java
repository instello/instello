package in.instello.module.auth.otp;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("instello.auth.otp")
public record OtpProperties(Duration ttl, int maxVerifyAttempts, int maxIssuesPerTtl) {
  public OtpProperties {
    if (ttl.toMinutes() < 1 || maxVerifyAttempts < 1 || maxIssuesPerTtl < 1) {
      throw new IllegalArgumentException(
          "OTP lifetime must be at least one minute and limits positive");
    }
  }
}
