package in.instello.module.auth.otp;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("instello.auth.otp")
public record OtpProperties(Duration ttl, int maxVerifyAttempts) {}
