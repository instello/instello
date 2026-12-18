package in.instello.module.auth.otp;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OtpConfiguration {

  @Bean
  SecretKeySpec otpHmacKey(@Value("${instello.auth.otp.hmac-key:}") String secret) {
    // A single development instance can use an ephemeral key. Replicas need the same secret.
    byte[] bytes =
        secret.isBlank()
            ? new SecureRandom().generateSeed(32)
            : secret.getBytes(StandardCharsets.UTF_8);
    if (bytes.length < 32)
      throw new IllegalArgumentException("OTP HMAC key must be at least 32 bytes");
    return new SecretKeySpec(bytes, "HmacSHA256");
  }
}
