package in.instello.module.auth.otp;

import in.instello.module.user.entity.User;
import in.instello.module.user.repository.UserRepository;
import in.instello.notification.email.EmailTemplateService;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpService {

  private final OtpGenerator otpGenerator;
  private final OtpStore otpStore;
  private final UserRepository userRepository;
  private final EmailTemplateService emailTemplateService;
  private final OtpProperties properties;

  public void requestLoginOtp(String email) {
    String normalizedEmail = normalize(email);
    issue(OtpPurpose.LOGIN, normalizedEmail, () -> verifiedUser(normalizedEmail).isPresent());
  }

  public User verifyLoginOtp(String email, String code) {
    String normalizedEmail = normalize(email);
    consume(OtpPurpose.LOGIN, normalizedEmail, code);

    return verifiedUser(normalizedEmail).orElseThrow(InvalidOtpException::new);
  }

  /**
   * Issues an email-verification code. The email is only sent when {@code shouldDeliver} returns
   * true so callers cannot probe which accounts exist.
   */
  public void requestEmailVerificationOtp(String email, BooleanSupplier shouldDeliver) {
    this.issue(OtpPurpose.EMAIL_VERIFICATION, normalize(email), shouldDeliver);
  }

  /**
   * Validates and consumes an email-verification code, throwing {@link InvalidOtpException}
   * otherwise.
   */
  public void verifyEmailVerificationOtp(String email, String code) {
    this.consume(OtpPurpose.EMAIL_VERIFICATION, normalize(email), code);
  }

  private void issue(OtpPurpose purpose, String normalizedEmail, BooleanSupplier shouldDeliver) {
    String prefix = keyPrefix(purpose, normalizedEmail);

    if (!shouldDeliver.getAsBoolean()) {
      return;
    }

    String code = otpGenerator.generate();
    otpStore.issue(prefix, code);
    emailTemplateService.sendOtp(normalizedEmail, code, (int) properties.ttl().toMinutes());
  }

  private void consume(OtpPurpose purpose, String normalizedEmail, String code) {
    String prefix = keyPrefix(purpose, normalizedEmail);
    if (!otpStore.consume(prefix, code)) {
      throw new InvalidOtpException();
    }
  }

  private Optional<User> verifiedUser(String email) {
    return userRepository
        .findWithAuthoritiesByEmailIgnoreCase(email)
        .filter(user -> user.getEmailVerifiedAt() != null);
  }

  private String keyPrefix(OtpPurpose purpose, String normalizedEmail) {
    return "otp:" + purpose.key() + ":" + otpStore.identity(normalizedEmail);
  }

  private static String normalize(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }
}
