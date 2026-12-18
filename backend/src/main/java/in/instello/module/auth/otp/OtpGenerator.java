package in.instello.module.auth.otp;

import java.security.SecureRandom;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class OtpGenerator {

  private static final int OTP_LENGTH = 6;
  private static final int BOUND = (int) Math.pow(10, OTP_LENGTH);

  private final SecureRandom secureRandom = new SecureRandom();

  public String generate() {
    return String.format(Locale.ROOT, "%0" + OTP_LENGTH + "d", secureRandom.nextInt(BOUND));
  }
}
