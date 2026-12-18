package in.instello.module.auth.otp;

import in.instello.redis.RedisService;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

@Component
public class OtpStore {
  private final RedisService redis;
  private final OtpProperties properties;
  private final SecretKeySpec otpHmacKey;

  private final RedisScript<Long> issueScript;
  private final RedisScript<Long> consumeScript;

  public OtpStore(
      RedisService redis,
      OtpProperties properties,
      SecretKeySpec otpHmacKey,
      @Qualifier("otpIssueScript") RedisScript<Long> issueScript,
      @Qualifier("otpConsumeScript") RedisScript<Long> consumeScript) {
    this.redis = redis;
    this.properties = properties;
    this.otpHmacKey = otpHmacKey;
    this.issueScript = issueScript;
    this.consumeScript = consumeScript;
  }

  String identity(String email) {
    return digest("email:" + email);
  }

  void issue(String prefix, String code) {
    redis.execute(
        issueScript,
        List.of(prefix),
        digest(prefix + ":" + code),
        Long.toString(properties.ttl().toMillis()));
  }

  boolean consume(String prefix, String code) {
    return Long.valueOf(1)
        .equals(
            redis.execute(
                consumeScript,
                List.of(prefix),
                digest(prefix + ":" + code),
                Integer.toString(properties.maxVerifyAttempts())));
  }

  private String digest(String value) {
    try {
      Mac mac = Mac.getInstance(otpHmacKey.getAlgorithm());
      mac.init(otpHmacKey);
      return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("Could not protect OTP", e);
    }
  }
}
